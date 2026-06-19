package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.BoardStatus;
import com.rebootchan.domain.ModerationAction;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ReplyPost;
import com.rebootchan.domain.ThreadPost;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.dto.MediaAttachment;
import com.rebootchan.dto.ModerationDecision;
import com.rebootchan.repository.ActorRepository;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.ReplyPostRepository;
import com.rebootchan.repository.ThreadPostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class PostService {

    private final BoardRepository boardRepository;
    private final ThreadPostRepository threadPostRepository;
    private final ReplyPostRepository replyPostRepository;
    private final ActorRepository actorRepository;
    private final UploadStorageService uploadStorageService;
    private final AutoModService autoModService;
    private final AnonIdService anonIdService;
    private final RateLimitService rateLimitService;
    private final BanService banService;
    private final AuditLogService auditLogService;

    public PostService(
        BoardRepository boardRepository,
        ThreadPostRepository threadPostRepository,
        ReplyPostRepository replyPostRepository,
        ActorRepository actorRepository,
        UploadStorageService uploadStorageService,
        AutoModService autoModService,
        AnonIdService anonIdService,
        RateLimitService rateLimitService,
        BanService banService,
        AuditLogService auditLogService
    ) {
        this.boardRepository = boardRepository;
        this.threadPostRepository = threadPostRepository;
        this.replyPostRepository = replyPostRepository;
        this.actorRepository = actorRepository;
        this.uploadStorageService = uploadStorageService;
        this.autoModService = autoModService;
        this.anonIdService = anonIdService;
        this.rateLimitService = rateLimitService;
        this.banService = banService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ThreadPost createThread(String boardSlug, Actor actor, Optional<UserAccount> account, String title, String body, MultipartFile image) {
        Board board = activeBoard(boardSlug);
        if (board.isLocked()) {
            throw new IllegalStateException("This channel is locked.");
        }
        banService.assertAllowed(actor, board);
        rateLimitService.check(actor, "thread:" + board.getId(), 2, Duration.ofMinutes(5));

        MediaAttachment media = uploadStorageService.store(image);
        if (!media.present()) {
            throw new IllegalArgumentException("New threads need an image.");
        }

        ModerationDecision decision = autoModService.evaluate(board, actor, safe(title) + "\n" + safe(body), media);
        ThreadPost thread = new ThreadPost();
        thread.setBoard(board);
        thread.setActor(actor);
        account.ifPresent(thread::setAccount);
        thread.setTitle(trimToLength(required(title, "Subject"), 120));
        thread.setBody(trimToLength(required(body, "Comment"), 5000));
        thread.setPublicAnonId("PENDING");
        thread.setImagePath(media.path());
        thread.setImageOriginalName(media.originalName());
        thread.setImageMimeType(media.mimeType());
        thread.setImageSha256(media.sha256());
        applyDecision(thread, decision);

        thread = threadPostRepository.saveAndFlush(thread);
        thread.setPublicAnonId(anonIdService.forThread(actor, thread));
        thread = threadPostRepository.save(thread);
        markAcceptedIfVisible(thread.getStatus(), actor);
        return thread;
    }

    @Transactional
    public ReplyPost createReply(long threadId, Actor actor, Optional<UserAccount> account, String body, MultipartFile image) {
        ThreadPost thread = threadPostRepository.findByIdAndStatus(threadId, PostStatus.VISIBLE)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        if (thread.isLocked()) {
            throw new IllegalStateException("This thread is locked.");
        }
        Board board = thread.getBoard();
        banService.assertAllowed(actor, board);
        rateLimitService.check(actor, "reply:" + thread.getId(), 6, Duration.ofMinutes(2));

        MediaAttachment media = uploadStorageService.store(image);
        if ((body == null || body.isBlank()) && !media.present()) {
            throw new IllegalArgumentException("Replies need text, an image, or both.");
        }

        ModerationDecision decision = autoModService.evaluate(board, actor, safe(body), media);
        ReplyPost reply = new ReplyPost();
        reply.setThread(thread);
        reply.setActor(actor);
        account.ifPresent(reply::setAccount);
        reply.setBody(trimToLength(body == null ? "" : body.trim(), 5000));
        reply.setPublicAnonId(anonIdService.forThread(actor, thread));
        reply.setImagePath(media.path());
        reply.setImageOriginalName(media.originalName());
        reply.setImageMimeType(media.mimeType());
        reply.setImageSha256(media.sha256());
        applyDecision(reply, decision);

        reply = replyPostRepository.save(reply);
        if (reply.getStatus() == PostStatus.VISIBLE) {
            countVisibleReply(thread, reply.getActor());
        }
        return reply;
    }

    @Transactional
    public void approveThread(long threadId, UserAccount moderator) {
        ThreadPost thread = threadPostRepository.findById(threadId)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        boolean newlyVisible = thread.getStatus() != PostStatus.VISIBLE;
        thread.setStatus(PostStatus.VISIBLE);
        thread.setModerationReason("Approved by " + moderator.getUsername());
        threadPostRepository.save(thread);
        if (newlyVisible) {
            markAcceptedIfVisible(thread.getStatus(), thread.getActor());
        }
        auditLogService.log(moderator, null, "THREAD_APPROVED", "ThreadPost", String.valueOf(threadId), "Approved thread on /" + thread.getBoard().getSlug() + "/");
    }

    @Transactional
    public void removeThread(long threadId, UserAccount moderator, String reason) {
        ThreadPost thread = threadPostRepository.findById(threadId)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        thread.setStatus(PostStatus.REMOVED);
        thread.setModerationReason(cleanReason(reason));
        threadPostRepository.save(thread);
        auditLogService.log(moderator, null, "THREAD_REMOVED", "ThreadPost", String.valueOf(threadId), cleanReason(reason));
    }

    @Transactional
    public void approveReply(long replyId, UserAccount moderator) {
        ReplyPost reply = replyPostRepository.findById(replyId)
            .orElseThrow(() -> new IllegalArgumentException("Reply not found."));
        boolean newlyVisible = reply.getStatus() != PostStatus.VISIBLE;
        reply.setStatus(PostStatus.VISIBLE);
        reply.setModerationReason("Approved by " + moderator.getUsername());
        replyPostRepository.save(reply);
        if (newlyVisible) {
            countVisibleReply(reply.getThread(), reply.getActor());
        }
        auditLogService.log(moderator, null, "REPLY_APPROVED", "ReplyPost", String.valueOf(replyId), "Approved reply in thread " + reply.getThread().getId());
    }

    @Transactional
    public void removeReply(long replyId, UserAccount moderator, String reason) {
        ReplyPost reply = replyPostRepository.findById(replyId)
            .orElseThrow(() -> new IllegalArgumentException("Reply not found."));
        boolean wasVisible = reply.getStatus() == PostStatus.VISIBLE;
        reply.setStatus(PostStatus.REMOVED);
        reply.setModerationReason(cleanReason(reason));
        replyPostRepository.save(reply);
        if (wasVisible && reply.getThread().getReplyCount() > 0) {
            ThreadPost thread = reply.getThread();
            thread.setReplyCount(thread.getReplyCount() - 1);
            threadPostRepository.save(thread);
        }
        auditLogService.log(moderator, null, "REPLY_REMOVED", "ReplyPost", String.valueOf(replyId), cleanReason(reason));
    }

    @Transactional
    public void toggleThreadLock(long threadId, UserAccount moderator) {
        ThreadPost thread = threadPostRepository.findById(threadId)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        thread.setLocked(!thread.isLocked());
        threadPostRepository.save(thread);
        auditLogService.log(moderator, null, "THREAD_LOCK_TOGGLED", "ThreadPost", String.valueOf(threadId), "Locked=" + thread.isLocked());
    }

    @Transactional
    public void toggleThreadPin(long threadId, UserAccount moderator) {
        ThreadPost thread = threadPostRepository.findById(threadId)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        thread.setPinned(!thread.isPinned());
        threadPostRepository.save(thread);
        auditLogService.log(moderator, null, "THREAD_PIN_TOGGLED", "ThreadPost", String.valueOf(threadId), "Pinned=" + thread.isPinned());
    }

    private Board activeBoard(String slug) {
        Board board = boardRepository.findBySlug(slug)
            .orElseThrow(() -> new IllegalArgumentException("Channel not found."));
        if (board.getStatus() != BoardStatus.ACTIVE) {
            throw new IllegalStateException("This channel is not open for posting.");
        }
        return board;
    }

    private void applyDecision(ThreadPost thread, ModerationDecision decision) {
        thread.setStatus(statusFor(decision.getAction()));
        thread.setModerationReason(decision.reasonText());
    }

    private void applyDecision(ReplyPost reply, ModerationDecision decision) {
        reply.setStatus(statusFor(decision.getAction()));
        reply.setModerationReason(decision.reasonText());
    }

    private PostStatus statusFor(ModerationAction action) {
        return switch (action) {
            case ALLOW, WARN -> PostStatus.VISIBLE;
            case QUEUE -> PostStatus.QUEUED;
            case REMOVE -> PostStatus.REMOVED;
        };
    }

    private void countVisibleReply(ThreadPost thread, Actor actor) {
        thread.setReplyCount(thread.getReplyCount() + 1);
        if (thread.getReplyCount() <= thread.getBoard().getBumpLimit()) {
            thread.setBumpedAt(Instant.now());
        }
        threadPostRepository.save(thread);
        actor.incrementAcceptedPosts();
        actorRepository.save(actor);
    }

    private void markAcceptedIfVisible(PostStatus status, Actor actor) {
        if (status == PostStatus.VISIBLE) {
            actor.incrementAcceptedPosts();
            actorRepository.save(actor);
        }
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String trimToLength(String value, int length) {
        return value.length() <= length ? value : value.substring(0, length);
    }

    private String cleanReason(String reason) {
        return reason == null || reason.isBlank() ? "Removed by moderation." : trimToLength(reason.trim(), 1000);
    }
}
