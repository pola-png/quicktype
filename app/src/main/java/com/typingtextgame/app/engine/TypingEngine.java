package com.typingtextgame.app.engine;

/**
 * Pure-Java typing game engine tracking character accuracy, WPM, streaks, and sentence completion.
 */
public class TypingEngine {

    public static final class InputResult {
        public final boolean sentenceCompleted;
        public final boolean madeMistake;
        public final int wpm;
        public final int accuracyPercent;

        public InputResult(boolean sentenceCompleted, boolean madeMistake, int wpm, int accuracyPercent) {
            this.sentenceCompleted = sentenceCompleted;
            this.madeMistake = madeMistake;
            this.wpm = wpm;
            this.accuracyPercent = accuracyPercent;
        }
    }

    private String targetSentence = "";
    private String typedText = "";
    private long startTimeMs = 0L;
    private long endTimeMs = 0L;

    private int totalKeystrokes = 0;
    private int totalCorrectKeystrokes = 0;
    private int sentencesCompleted = 0;
    private int currentStreak = 0;
    private int bestStreak = 0;
    private boolean mistakeInCurrentSentence = false;

    public void resetRound(String initialSentence) {
        this.targetSentence = initialSentence != null ? initialSentence : "";
        this.typedText = "";
        this.startTimeMs = 0L;
        this.endTimeMs = 0L;
        this.totalKeystrokes = 0;
        this.totalCorrectKeystrokes = 0;
        this.sentencesCompleted = 0;
        this.currentStreak = 0;
        this.bestStreak = 0;
        this.mistakeInCurrentSentence = false;
    }

    public void setNextSentence(String nextSentence) {
        this.targetSentence = nextSentence != null ? nextSentence : "";
        this.typedText = "";
        this.mistakeInCurrentSentence = false;
    }

    public InputResult onInputChanged(String newInput, long nowMs) {
        String safeInput = newInput != null ? newInput : "";
        if (startTimeMs == 0L && !safeInput.isEmpty()) {
            startTimeMs = nowMs;
        }

        boolean madeMistake = false;
        if (safeInput.length() > typedText.length()) {
            for (int i = typedText.length(); i < safeInput.length(); i++) {
                totalKeystrokes++;
                if (i < targetSentence.length() && safeInput.charAt(i) == targetSentence.charAt(i)) {
                    totalCorrectKeystrokes++;
                } else {
                    madeMistake = true;
                    mistakeInCurrentSentence = true;
                }
            }
        }

        this.typedText = safeInput;
        this.endTimeMs = nowMs;

        boolean completed = !targetSentence.isEmpty() && safeInput.equals(targetSentence);
        if (completed) {
            sentencesCompleted++;
            if (!mistakeInCurrentSentence) {
                currentStreak++;
                if (currentStreak > bestStreak) {
                    bestStreak = currentStreak;
                }
            } else {
                currentStreak = 0;
            }
        }

        return new InputResult(
                completed,
                madeMistake,
                calculateWpm(nowMs),
                calculateAccuracyPercent()
        );
    }

    public int calculateWpm(long nowMs) {
        if (startTimeMs == 0L || totalCorrectKeystrokes == 0) {
            return 0;
        }
        long elapsedMs = Math.max(500L, nowMs - startTimeMs);
        double minutes = elapsedMs / 60000.0;
        double words = totalCorrectKeystrokes / 5.0;
        return (int) Math.round(words / minutes);
    }

    public int calculateAccuracyPercent() {
        if (totalKeystrokes == 0) {
            return 100;
        }
        return Math.round((totalCorrectKeystrokes * 100f) / totalKeystrokes);
    }

    public boolean hasStarted() {
        return startTimeMs > 0L;
    }

    public String getTargetSentence() {
        return targetSentence;
    }

    public String getTypedText() {
        return typedText;
    }

    public int getSentencesCompleted() {
        return sentencesCompleted;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public long getElapsedMs(long nowMs) {
        if (startTimeMs == 0L) {
            return 0L;
        }
        long ref = endTimeMs > 0L ? Math.max(nowMs, endTimeMs) : nowMs;
        return Math.max(0L, ref - startTimeMs);
    }
}
