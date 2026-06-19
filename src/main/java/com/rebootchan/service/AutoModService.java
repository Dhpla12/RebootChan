package com.rebootchan.service;

import com.rebootchan.config.AppProperties;
import com.rebootchan.domain.Actor;
import com.rebootchan.domain.AutoModRule;
import com.rebootchan.domain.AutoModRuleType;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.ModerationAction;
import com.rebootchan.dto.MediaAttachment;
import com.rebootchan.dto.ModerationDecision;
import com.rebootchan.repository.AutoModRuleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Service
public class AutoModService {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("\\b[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}\\b");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\b(?:\\+?\\d[\\s.-]?){9,}\\b");

    private final AutoModRuleRepository autoModRuleRepository;
    private final AppProperties appProperties;

    public AutoModService(AutoModRuleRepository autoModRuleRepository, AppProperties appProperties) {
        this.autoModRuleRepository = autoModRuleRepository;
        this.appProperties = appProperties;
    }

    public ModerationDecision evaluate(Board board, Actor actor, String text, MediaAttachment media) {
        ModerationDecision decision = new ModerationDecision();
        String normalizedText = normalize(text);

        applyBaselineTextPolicy(decision, normalizedText);
        applyBaselineMediaPolicy(decision, board, actor, media);

        for (AutoModRule rule : rulesFor(board)) {
            if (matches(rule, normalizedText, media)) {
                decision.add(rule.getAction(), rule.getReason(), rule.getSeverity());
            }
        }

        return decision;
    }

    private void applyBaselineTextPolicy(ModerationDecision decision, String normalizedText) {
        if (normalizedText.length() > 5000) {
            decision.add(ModerationAction.REMOVE, "Post text is over the maximum length.", 70);
        }
        if (containsAny(normalizedText, List.of("porn", "nsfw", "nude", "onlyfans", "xxx"))) {
            decision.add(ModerationAction.REMOVE, "Explicit sexual content is not allowed on this site.", 95);
        }
        if (containsAny(normalizedText, List.of("kill yourself", "kys", "i hope you die"))) {
            decision.add(ModerationAction.REMOVE, "Harassment and self-harm encouragement are not allowed.", 95);
        }
        if (containsAny(normalizedText, List.of("real name is", "home address", "leak their address", "dox"))) {
            decision.add(ModerationAction.QUEUE, "Possible doxxing or private information needs moderator review.", 85);
        }
        if (EMAIL_PATTERN.matcher(normalizedText).find() || PHONE_PATTERN.matcher(normalizedText).find()) {
            decision.add(ModerationAction.QUEUE, "Possible personal contact information needs moderator review.", 70);
        }
        int urlCount = 0;
        var matcher = URL_PATTERN.matcher(normalizedText);
        while (matcher.find()) {
            urlCount++;
        }
        if (urlCount > 2) {
            decision.add(ModerationAction.QUEUE, "Multiple links in one post trigger spam review.", 50);
        }
    }

    private void applyBaselineMediaPolicy(ModerationDecision decision, Board board, Actor actor, MediaAttachment media) {
        if (media == null || !media.present()) {
            return;
        }
        String filename = normalize(media.originalName());
        if (containsAny(filename, List.of("porn", "nsfw", "nude", "explicit", "xxx"))) {
            decision.add(ModerationAction.REMOVE, "Image filename suggests explicit content.", 90);
        }

        if (board.isRequiresMediaReview() || appProperties.getMediaReviewMode() == AppProperties.MediaReviewMode.ALL) {
            decision.add(ModerationAction.QUEUE, "Uploaded media must be approved before becoming public.", 65);
            return;
        }
        if (appProperties.getMediaReviewMode() == AppProperties.MediaReviewMode.NEW_ACTORS && actor.getAcceptedPostCount() < 5) {
            decision.add(ModerationAction.QUEUE, "New anonymous identities need media approval first.", 60);
        }
    }

    private List<AutoModRule> rulesFor(Board board) {
        List<AutoModRule> rules = new ArrayList<>(autoModRuleRepository.findByEnabledTrueAndBoardIsNullOrderBySeverityDesc());
        rules.addAll(autoModRuleRepository.findByEnabledTrueAndBoardOrderBySeverityDesc(board));
        return rules;
    }

    private boolean matches(AutoModRule rule, String normalizedText, MediaAttachment media) {
        String pattern = rule.getPattern() == null ? "" : rule.getPattern();
        String normalizedPattern = normalize(pattern);
        AutoModRuleType type = rule.getType();
        return switch (type) {
            case KEYWORD -> normalizedText.contains(normalizedPattern);
            case REGEX -> regexMatches(pattern, normalizedText);
            case LINK_DOMAIN -> normalizedText.contains(normalizedPattern);
            case FILENAME_KEYWORD -> media != null && media.originalName() != null && normalize(media.originalName()).contains(normalizedPattern);
            case MIME_TYPE -> media != null && media.mimeType() != null && normalize(media.mimeType()).contains(normalizedPattern);
            case MAX_TEXT_LENGTH -> exceedsLength(pattern, normalizedText);
        };
    }

    private boolean regexMatches(String pattern, String normalizedText) {
        try {
            return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(normalizedText).find();
        } catch (PatternSyntaxException e) {
            return false;
        }
    }

    private boolean exceedsLength(String pattern, String normalizedText) {
        try {
            return normalizedText.length() > Integer.parseInt(pattern.trim());
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean containsAny(String text, List<String> terms) {
        return terms.stream().anyMatch(text::contains);
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
