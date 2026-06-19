package com.rebootchan.config;

import com.rebootchan.domain.AccountRole;
import com.rebootchan.domain.AutoModRule;
import com.rebootchan.domain.AutoModRuleType;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.BoardStatus;
import com.rebootchan.domain.ModerationAction;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.AutoModRuleRepository;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(
        AppProperties appProperties,
        BoardRepository boardRepository,
        UserAccountRepository userAccountRepository,
        AutoModRuleRepository autoModRuleRepository,
        PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!userAccountRepository.existsByUsername("admin")) {
                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode(appProperties.getDefaultAdminPassword()));
                admin.setRole(AccountRole.ADMIN);
                userAccountRepository.save(admin);
            }

            if (boardRepository.count() == 0) {
                seedBoard(boardRepository, "meta", "Site Feedback", "Discuss the site, rules, channels, and moderation choices.");
                seedBoard(boardRepository, "tech", "Technology", "Computing, programming, hardware, software, and engineering culture.");
                seedBoard(boardRepository, "science", "Science", "Physics, biology, space, papers, experiments, and serious curiosity.");
                seedBoard(boardRepository, "art", "Art", "Original art, critique, process, tools, studies, and visual culture.");
                seedBoard(boardRepository, "memes", "Memes", "Image macros, jokes, remix culture, and low-stakes nonsense without harassment.");
            }

            if (autoModRuleRepository.count() == 0) {
                seedRule(autoModRuleRepository, "Block explicit keyword: porn", AutoModRuleType.KEYWORD, "porn", ModerationAction.REMOVE, "Explicit sexual content is not allowed.", 95);
                seedRule(autoModRuleRepository, "Block explicit keyword: nsfw", AutoModRuleType.KEYWORD, "nsfw", ModerationAction.REMOVE, "Explicit sexual content is not allowed.", 95);
                seedRule(autoModRuleRepository, "Block explicit keyword: nude", AutoModRuleType.KEYWORD, "nude", ModerationAction.REMOVE, "Explicit sexual content is not allowed.", 95);
                seedRule(autoModRuleRepository, "Queue doxxing-like phrase", AutoModRuleType.KEYWORD, "home address", ModerationAction.QUEUE, "Possible private information requires review.", 80);
                seedRule(autoModRuleRepository, "Queue phone-like numbers", AutoModRuleType.REGEX, "\\b(?:\\+?\\d[\\s.-]?){9,}\\b", ModerationAction.QUEUE, "Possible personal contact information requires review.", 70);
                seedRule(autoModRuleRepository, "Queue long posts", AutoModRuleType.MAX_TEXT_LENGTH, "2500", ModerationAction.QUEUE, "Very long posts require moderator review.", 35);
            }
        };
    }

    private void seedBoard(BoardRepository boardRepository, String slug, String name, String description) {
        Board board = new Board();
        board.setSlug(slug);
        board.setName(name);
        board.setDescription(description);
        board.setRules("""
            No harassment, hate, explicit sexual content, threats, doxxing, or targeted abuse.
            Stay broadly on topic for this channel.
            Do not use anonymity to organize pile-ons or evade moderation.
            """);
        board.setStatus(BoardStatus.ACTIVE);
        board.setRequiresMediaReview(true);
        boardRepository.save(board);
    }

    private void seedRule(
        AutoModRuleRepository repository,
        String name,
        AutoModRuleType type,
        String pattern,
        ModerationAction action,
        String reason,
        int severity
    ) {
        AutoModRule rule = new AutoModRule();
        rule.setName(name);
        rule.setType(type);
        rule.setPattern(pattern);
        rule.setAction(action);
        rule.setReason(reason);
        rule.setSeverity(severity);
        repository.save(rule);
    }
}
