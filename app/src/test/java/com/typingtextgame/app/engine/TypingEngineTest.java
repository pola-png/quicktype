package com.typingtextgame.app.engine;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TypingEngineTest {

    @Test
    public void perfectSentenceUpdatesStatsAndStreak() {
        TypingEngine engine = new TypingEngine();
        engine.resetRound("Hello world");

        TypingEngine.InputResult step1 = engine.onInputChanged("Hello", 1000L);
        assertFalse(step1.sentenceCompleted);
        assertFalse(step1.madeMistake);
        assertEquals(100, step1.accuracyPercent);

        // 11 chars in 6 seconds => (11/5) / 0.1 = 22 WPM
        TypingEngine.InputResult step2 = engine.onInputChanged("Hello world", 7000L);
        assertTrue(step2.sentenceCompleted);
        assertFalse(step2.madeMistake);
        assertEquals(100, step2.accuracyPercent);
        assertEquals(22, step2.wpm);
        assertEquals(1, engine.getSentencesCompleted());
        assertEquals(1, engine.getCurrentStreak());
        assertEquals(1, engine.getBestStreak());
    }

    @Test
    public void typoResetsStreakAndLowersAccuracy() {
        TypingEngine engine = new TypingEngine();
        engine.resetRound("cat");

        TypingEngine.InputResult typo = engine.onInputChanged("cx", 1000L);
        assertTrue(typo.madeMistake);
        assertFalse(typo.sentenceCompleted);
        assertEquals(50, typo.accuracyPercent);

        // Backspace and fix to complete sentence
        engine.onInputChanged("c", 1500L);
        TypingEngine.InputResult fixed = engine.onInputChanged("cat", 2500L);
        assertTrue(fixed.sentenceCompleted);
        assertEquals(1, engine.getSentencesCompleted());
        assertEquals(0, engine.getCurrentStreak());
        // 3 correct out of 4 total keystrokes => 75%
        assertEquals(75, fixed.accuracyPercent);
    }
}
