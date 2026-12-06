package com.typingtextgame.app.data;

import com.typingtextgame.app.model.Difficulty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Curated offline sentence bank grouped by difficulty for instant, zero-latency play.
 */
public final class SentenceBank {

    private static final List<String> EASY_SENTENCES = Arrays.asList(
            "The quick brown fox jumps over the lazy dog.",
            "Keep your eyes on the road and hands on the wheel.",
            "Fresh coffee smells great on a quiet morning.",
            "She likes to read books by the sunny window.",
            "A small step every day leads to big results.",
            "The blue bird sang a sweet song in the tree.",
            "We walked along the beach as the sun went down.",
            "Good things come to those who work with patience.",
            "Raindrops tapped softly against the glass window.",
            "He packed his bag and left early for the train.",
            "Music makes even the longest drive feel short.",
            "Always save your work before closing the app.",
            "The cat curled up on the warm sofa to sleep.",
            "Bright stars lit up the clear desert sky.",
            "Practice a little bit each day to get faster.",
            "The bakery down the street sells warm bread.",
            "A cold glass of water feels great after a run.",
            "They laughed together at the funny old movie.",
            "Spring brings green leaves and colorful flowers.",
            "Clean code is easy to read and fun to share."
    );

    private static final List<String> MEDIUM_SENTENCES = Arrays.asList(
            "Typing quickly requires steady rhythm rather than rushing every keystroke.",
            "Whenever the power flickered, everyone paused and looked toward the hallway.",
            "Mountain trails can change from sunny meadows to misty ridges in minutes.",
            "She organized her desk carefully before starting the afternoon design review.",
            "Learning a new skill feels awkward at first, then suddenly clicks into place.",
            "The museum exhibit featured ancient maps, brass compasses, and travel journals.",
            "A reliable routine helps you stay focused even when your schedule gets busy.",
            "Before launching the update, the team tested every screen on multiple devices.",
            "Thunder rumbled across the valley while cool wind swept through the pines.",
            "Great user interfaces feel effortless because every detail was thoughtfully planned.",
            "He double-checked the coordinates twice before printing the final route sheet.",
            "Modern smartphones pack more computing power than early space capsules.",
            "Consistency beats intensity when building lasting habits over several months.",
            "The chef balanced sweet citrus with roasted garlic and cracked black pepper.",
            "Clear communication prevents small misunderstandings from turning into delays.",
            "During the storm, streetlights reflected off the wet cobblestones like gold."
    );

    private static final List<String> HARD_SENTENCES = Arrays.asList(
            "Precision under pressure separates seasoned typists from frantic key-mashers; breathe, focus, and glide!",
            "Although the algorithm looked simple on paper, edge cases in Unicode parsing required careful unit tests.",
            "\"Never mistake motion for progress,\" she reminded the crew, checking her watch at 07:45 AM.",
            "Synchronizing distributed caches across three regions demands strict timeouts, idempotency, and observability.",
            "Between 1995 and 2025, mobile keyboards evolved from numeric T9 keypads to gesture-driven neural decoders.",
            "Curiosity—paired with disciplined execution—turns vague ideas into polished products people love using.",
            "Zero-allocation rendering loops keep frame times under 16ms, ensuring buttery-smooth 60fps animations.",
            "When debugging intermittent race conditions, deterministic replay logs are worth their weight in gold.",
            "The symphony's crescendo echoed through the grand hall, captivating 1,200 listeners in breathless silence.",
            "Optimize for readability first: clever one-liners often become tomorrow's hardest-to-maintain puzzles."
    );

    private final Random random;
    private final List<String> deck = new ArrayList<>();
    private Difficulty currentDifficulty = Difficulty.EASY;
    private int deckIndex = 0;

    public SentenceBank() {
        this(new Random());
    }

    public SentenceBank(Random random) {
        this.random = random;
        reloadDeck(Difficulty.EASY);
    }

    public void setDifficulty(Difficulty difficulty) {
        if (this.currentDifficulty != difficulty || deck.isEmpty()) {
            reloadDeck(difficulty);
        }
    }

    public String nextSentence() {
        if (deckIndex >= deck.size()) {
            reloadDeck(currentDifficulty);
        }
        return deck.get(deckIndex++);
    }

    private void reloadDeck(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
        deck.clear();
        switch (difficulty) {
            case EASY:
                deck.addAll(EASY_SENTENCES);
                break;
            case MEDIUM:
                deck.addAll(MEDIUM_SENTENCES);
                break;
            case HARD:
                deck.addAll(HARD_SENTENCES);
                break;
        }
        Collections.shuffle(deck, random);
        deckIndex = 0;
    }
}
