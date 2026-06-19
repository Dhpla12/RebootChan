package com.rebootchan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;

@Entity
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 96)
    private String tokenHash;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant lastSeenAt;

    @Column(nullable = false)
    private int acceptedPostCount;

    @Column(nullable = false)
    private int trustScore;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        lastSeenAt = now;
        trustScore = 0;
    }

    @PreUpdate
    public void preUpdate() {
        lastSeenAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }

    public int getAcceptedPostCount() {
        return acceptedPostCount;
    }

    public void setAcceptedPostCount(int acceptedPostCount) {
        this.acceptedPostCount = acceptedPostCount;
    }

    public int getTrustScore() {
        return trustScore;
    }

    public void setTrustScore(int trustScore) {
        this.trustScore = trustScore;
    }

    public void incrementAcceptedPosts() {
        acceptedPostCount++;
        trustScore = Math.min(100, trustScore + 1);
    }
}
