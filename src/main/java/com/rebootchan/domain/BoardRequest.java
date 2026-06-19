package com.rebootchan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

import java.time.Instant;

@Entity
public class BoardRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Actor requester;

    @Column(nullable = false, length = 24)
    private String proposedSlug;

    @Column(nullable = false, length = 80)
    private String proposedName;

    @Column(nullable = false, length = 1000)
    private String contentDescription;

    @Column(nullable = false, length = 2000)
    private String rationale;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BoardRequestStatus status = BoardRequestStatus.PENDING;

    @Column(length = 1000)
    private String reviewerComment;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserAccount reviewer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Board approvedBoard;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant reviewedAt;

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Actor getRequester() {
        return requester;
    }

    public void setRequester(Actor requester) {
        this.requester = requester;
    }

    public String getProposedSlug() {
        return proposedSlug;
    }

    public void setProposedSlug(String proposedSlug) {
        this.proposedSlug = proposedSlug;
    }

    public String getProposedName() {
        return proposedName;
    }

    public void setProposedName(String proposedName) {
        this.proposedName = proposedName;
    }

    public String getContentDescription() {
        return contentDescription;
    }

    public void setContentDescription(String contentDescription) {
        this.contentDescription = contentDescription;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public BoardRequestStatus getStatus() {
        return status;
    }

    public void setStatus(BoardRequestStatus status) {
        this.status = status;
    }

    public String getReviewerComment() {
        return reviewerComment;
    }

    public void setReviewerComment(String reviewerComment) {
        this.reviewerComment = reviewerComment;
    }

    public UserAccount getReviewer() {
        return reviewer;
    }

    public void setReviewer(UserAccount reviewer) {
        this.reviewer = reviewer;
    }

    public Board getApprovedBoard() {
        return approvedBoard;
    }

    public void setApprovedBoard(Board approvedBoard) {
        this.approvedBoard = approvedBoard;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
