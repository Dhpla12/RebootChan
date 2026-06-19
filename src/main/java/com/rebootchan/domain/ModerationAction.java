package com.rebootchan.domain;

public enum ModerationAction {
    ALLOW(0),
    WARN(1),
    QUEUE(2),
    REMOVE(3);

    private final int rank;

    ModerationAction(int rank) {
        this.rank = rank;
    }

    public boolean strongerThan(ModerationAction other) {
        return rank > other.rank;
    }
}
