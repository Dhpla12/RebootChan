package com.rebootchan.service;

import com.rebootchan.config.AppProperties;
import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.ModerationAction;
import com.rebootchan.dto.MediaAttachment;
import com.rebootchan.dto.ModerationDecision;
import com.rebootchan.repository.AutoModRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AutoModServiceTest {

    private AutoModService autoModService;
    private Board board;
    private Actor actor;

    @BeforeEach
    void setUp() {
        AutoModRuleRepository repository = mock(AutoModRuleRepository.class);
        when(repository.findByEnabledTrueAndBoardIsNullOrderBySeverityDesc()).thenReturn(List.of());
        when(repository.findByEnabledTrueAndBoardOrderBySeverityDesc(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());

        AppProperties properties = new AppProperties();
        properties.setMediaReviewMode(AppProperties.MediaReviewMode.ALL);

        autoModService = new AutoModService(repository, properties);
        board = new Board();
        board.setSlug("tech");
        board.setName("Technology");
        board.setDescription("Technology discussion");
        board.setRules("No harassment.");
        board.setRequiresMediaReview(true);

        actor = new Actor();
        actor.setAcceptedPostCount(10);
    }

    @Test
    void explicitSexualContentIsRemoved() {
        ModerationDecision decision = autoModService.evaluate(board, actor, "please post nsfw images", emptyMedia());

        assertThat(decision.getAction()).isEqualTo(ModerationAction.REMOVE);
        assertThat(decision.reasonText()).contains("Explicit sexual content");
    }

    @Test
    void uploadedMediaIsQueuedForReview() {
        MediaAttachment media = new MediaAttachment("2026/06/test.png", "test.png", "image/png", "hash");

        ModerationDecision decision = autoModService.evaluate(board, actor, "clean post", media);

        assertThat(decision.getAction()).isEqualTo(ModerationAction.QUEUE);
        assertThat(decision.reasonText()).contains("Uploaded media");
    }

    @Test
    void privateInformationSignalsAreQueued() {
        ModerationDecision decision = autoModService.evaluate(board, actor, "their email is person@example.com", emptyMedia());

        assertThat(decision.getAction()).isEqualTo(ModerationAction.QUEUE);
        assertThat(decision.reasonText()).contains("contact information");
    }

    private MediaAttachment emptyMedia() {
        return new MediaAttachment(null, null, null, null);
    }
}
