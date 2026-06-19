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
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Actor reporter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportTargetType targetType;

    @ManyToOne(fetch = FetchType.LAZY)
    private ThreadPost threadPost;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReplyPost replyPost;

    @ManyToOne(fetch = FetchType.LAZY)
    private Actor targetActor;

    @Column(length = 16)
    private String targetPublicAnonId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ReportReason reason;

    @Column(nullable = false, length = 2000)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserAccount resolver;

    @Column(length = 1000)
    private String resolutionNote;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant resolvedAt;

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Actor getReporter() {
        return reporter;
    }

    public void setReporter(Actor reporter) {
        this.reporter = reporter;
    }

    public ReportTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(ReportTargetType targetType) {
        this.targetType = targetType;
    }

    public ThreadPost getThreadPost() {
        return threadPost;
    }

    public void setThreadPost(ThreadPost threadPost) {
        this.threadPost = threadPost;
    }

    public ReplyPost getReplyPost() {
        return replyPost;
    }

    public void setReplyPost(ReplyPost replyPost) {
        this.replyPost = replyPost;
    }

    public Actor getTargetActor() {
        return targetActor;
    }

    public void setTargetActor(Actor targetActor) {
        this.targetActor = targetActor;
    }

    public String getTargetPublicAnonId() {
        return targetPublicAnonId;
    }

    public void setTargetPublicAnonId(String targetPublicAnonId) {
        this.targetPublicAnonId = targetPublicAnonId;
    }

    public ReportReason getReason() {
        return reason;
    }

    public void setReason(ReportReason reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public UserAccount getResolver() {
        return resolver;
    }

    public void setResolver(UserAccount resolver) {
        this.resolver = resolver;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
