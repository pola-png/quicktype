package com.typingtextgame.app.model;

/**
 * Available quick-play game modes.
 */
public enum GameMode {
    SPRINT_30("30s Sprint", 30, 0),
    CLASSIC_60("60s Classic", 60, 0),
    FIVE_SENTENCES("5 Sentences", 0, 5),
    ENDLESS("Endless", 0, 0);

    private final String label;
    private final int durationSeconds;
    private final int targetSentenceCount;

    GameMode(String label, int durationSeconds, int targetSentenceCount) {
        this.label = label;
        this.durationSeconds = durationSeconds;
        this.targetSentenceCount = targetSentenceCount;
    }

    public String getLabel() {
        return label;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getTargetSentenceCount() {
        return targetSentenceCount;
    }

    public boolean isTimed() {
        return durationSeconds > 0;
    }

    public boolean hasSentenceGoal() {
        return targetSentenceCount > 0;
    }
}
