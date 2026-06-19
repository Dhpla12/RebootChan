package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.BoardRequest;
import com.rebootchan.domain.BoardRequestStatus;
import com.rebootchan.domain.BoardStatus;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.BoardRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class BoardRequestService {

    private final BoardRequestRepository boardRequestRepository;
    private final BoardRepository boardRepository;
    private final AuditLogService auditLogService;

    public BoardRequestService(BoardRequestRepository boardRequestRepository, BoardRepository boardRepository, AuditLogService auditLogService) {
        this.boardRequestRepository = boardRequestRepository;
        this.boardRepository = boardRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public BoardRequest submit(Actor requester, String slug, String name, String contentDescription, String rationale) {
        String normalizedSlug = normalizeSlug(slug);
        if (normalizedSlug.length() < 2) {
            throw new IllegalArgumentException("Channel short code must be at least 2 characters.");
        }
        if (boardRepository.existsBySlug(normalizedSlug)) {
            throw new IllegalArgumentException("A channel with that short code already exists.");
        }
        BoardRequest request = new BoardRequest();
        request.setRequester(requester);
        request.setProposedSlug(normalizedSlug);
        request.setProposedName(required(name, "Channel name"));
        request.setContentDescription(required(contentDescription, "Content description"));
        request.setRationale(required(rationale, "Reason"));
        return boardRequestRepository.save(request);
    }

    @Transactional
    public Board approve(long requestId, UserAccount reviewer, String comment) {
        BoardRequest request = boardRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Channel request not found."));
        if (request.getStatus() != BoardRequestStatus.PENDING) {
            throw new IllegalStateException("This channel request has already been reviewed.");
        }
        if (boardRepository.existsBySlug(request.getProposedSlug())) {
            throw new IllegalStateException("A channel with that short code now exists.");
        }
        Board board = new Board();
        board.setSlug(request.getProposedSlug());
        board.setName(request.getProposedName());
        board.setDescription(request.getContentDescription());
        board.setRules("""
            No harassment, hate, explicit sexual content, threats, doxxing, or targeted abuse.
            Keep posts relevant to the channel theme.
            Uploaded media may be held for moderator approval.
            """);
        board.setStatus(BoardStatus.ACTIVE);
        board.setRequiresMediaReview(true);
        board = boardRepository.save(board);

        request.setStatus(BoardRequestStatus.APPROVED);
        request.setReviewer(reviewer);
        request.setReviewerComment(comment);
        request.setApprovedBoard(board);
        request.setReviewedAt(Instant.now());
        boardRequestRepository.save(request);
        auditLogService.log(reviewer, null, "BOARD_REQUEST_APPROVED", "BoardRequest", String.valueOf(requestId), "Approved /" + board.getSlug() + "/");
        return board;
    }

    @Transactional
    public void reject(long requestId, UserAccount reviewer, String comment) {
        BoardRequest request = boardRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Channel request not found."));
        if (request.getStatus() != BoardRequestStatus.PENDING) {
            throw new IllegalStateException("This channel request has already been reviewed.");
        }
        request.setStatus(BoardRequestStatus.REJECTED);
        request.setReviewer(reviewer);
        request.setReviewerComment(comment);
        request.setReviewedAt(Instant.now());
        boardRequestRepository.save(request);
        auditLogService.log(reviewer, null, "BOARD_REQUEST_REJECTED", "BoardRequest", String.valueOf(requestId), "Rejected /" + request.getProposedSlug() + "/");
    }

    private String normalizeSlug(String value) {
        String lower = value == null ? "" : value.toLowerCase(Locale.ROOT);
        String normalized = lower.replaceAll("[^a-z0-9-]", "-")
            .replaceAll("-+", "-")
            .replaceAll("^-|-$", "");
        return normalized.length() > 24 ? normalized.substring(0, 24) : normalized;
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }
}
