package com.typingtextgame.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.typingtextgame.app.data.SentenceBank;
import com.typingtextgame.app.databinding.ActivityMainBinding;
import com.typingtextgame.app.engine.TypingEngine;
import com.typingtextgame.app.model.Difficulty;
import com.typingtextgame.app.model.GameMode;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "quicktype_prefs";
    private static final String KEY_BEST_WPM = "best_wpm";
    private static final String KEY_HAPTIC_ENABLED = "haptic_enabled";

    private ActivityMainBinding binding;
    private SharedPreferences prefs;

    private final SentenceBank sentenceBank = new SentenceBank();
    private final TypingEngine engine = new TypingEngine();

    private GameMode currentMode = GameMode.SPRINT_30;
    private Difficulty currentDifficulty = Difficulty.EASY;
    private boolean hapticEnabled = true;
    private boolean roundFinished = false;
    private boolean suppressTextWatcher = false;

    private CountDownTimer countDownTimer;
    private final Handler liveUpdateHandler = new Handler(Looper.getMainLooper());
    private final Runnable liveWpmRunnable = new Runnable() {
        @Override
        public void run() {
            if (!roundFinished && engine.hasStarted()) {
                binding.tvWpm.setText(String.valueOf(engine.calculateWpm(System.currentTimeMillis())));
                if (!currentMode.isTimed() && !currentMode.hasSentenceGoal()) {
                    long sec = engine.getElapsedMs(System.currentTimeMillis()) / 1000L;
                    binding.tvTimerOrLeft.setText(sec + "s");
                }
                liveUpdateHandler.postDelayed(this, 250L);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        applySystemBarInsets();

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        hapticEnabled = prefs.getBoolean(KEY_HAPTIC_ENABLED, true);
        updateBestWpmBadge(prefs.getInt(KEY_BEST_WPM, 0));
        updateHapticButton();

        setupModeChips();
        setupDifficultyChips();
        setupControls();
        setupTypingWatcher();

        startNewRound();
    }

    private void applySystemBarInsets() {
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), binding.getRoot());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimers();
    }

    private void setupModeChips() {
        binding.chipGroupMode.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipSprint30) {
                currentMode = GameMode.SPRINT_30;
            } else if (id == R.id.chipClassic60) {
                currentMode = GameMode.CLASSIC_60;
            } else if (id == R.id.chipFiveSentences) {
                currentMode = GameMode.FIVE_SENTENCES;
            } else if (id == R.id.chipEndless) {
                currentMode = GameMode.ENDLESS;
            }
            startNewRound();
        });
    }

    private void setupDifficultyChips() {
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipEasy) {
                currentDifficulty = Difficulty.EASY;
            } else if (id == R.id.chipMedium) {
                currentDifficulty = Difficulty.MEDIUM;
            } else if (id == R.id.chipHard) {
                currentDifficulty = Difficulty.HARD;
            }
            sentenceBank.setDifficulty(currentDifficulty);
            startNewRound();
        });
    }

    private void setupControls() {
        binding.cardSentence.setOnClickListener(v -> focusInputAndShowKeyboard());
        binding.btnRestart.setOnClickListener(v -> startNewRound());
        binding.btnPlayAgain.setOnClickListener(v -> startNewRound());
        binding.btnFinishEndless.setOnClickListener(v -> finishRound());
        binding.btnHaptic.setOnClickListener(v -> {
            hapticEnabled = !hapticEnabled;
            prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, hapticEnabled).apply();
            updateHapticButton();
        });
    }

    private void setupTypingWatcher() {
        binding.etTypingInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressTextWatcher || roundFinished) {
                    return;
                }

                boolean wasStarted = engine.hasStarted();
                TypingEngine.InputResult result = engine.onInputChanged(
                        s.toString(),
                        System.currentTimeMillis()
                );

                if (!wasStarted && engine.hasStarted()) {
                    onFirstKeystroke();
                }

                if (result.madeMistake && hapticEnabled) {
                    binding.etTypingInput.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                }

                binding.tvWpm.setText(String.valueOf(result.wpm));
                binding.tvAccuracy.setText(result.accuracyPercent + "%");
                binding.tvStreak.setText(String.valueOf(engine.getCurrentStreak()));

                if (result.sentenceCompleted) {
                    if (hapticEnabled) {
                        binding.cardSentence.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                    }
                    onSentenceCompleted();
                } else {
                    renderSentenceHighlight();
                }
            }
        });
    }

    private void onFirstKeystroke() {
        liveUpdateHandler.removeCallbacks(liveWpmRunnable);
        liveUpdateHandler.postDelayed(liveWpmRunnable, 250L);

        if (currentMode.isTimed()) {
            startCountdown(currentMode.getDurationSeconds());
        }
    }

    private void startCountdown(int seconds) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(seconds * 1000L, 250L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long sec = (millisUntilFinished + 999L) / 1000L;
                binding.tvTimerOrLeft.setText(sec + "s");
            }

            @Override
            public void onFinish() {
                binding.tvTimerOrLeft.setText("0s");
                finishRound();
            }
        }.start();
    }

    private void onSentenceCompleted() {
        int completed = engine.getSentencesCompleted();
        if (currentMode.hasSentenceGoal()) {
            int left = Math.max(0, currentMode.getTargetSentenceCount() - completed);
            binding.tvTimerOrLeft.setText(String.valueOf(left));
            if (left == 0) {
                finishRound();
                return;
            }
        }

        engine.setNextSentence(sentenceBank.nextSentence());
        suppressTextWatcher = true;
        binding.etTypingInput.setText("");
        suppressTextWatcher = false;

        updateSentenceCounter();
        renderSentenceHighlight();
    }

    private void startNewRound() {
        cancelTimers();
        roundFinished = false;

        sentenceBank.setDifficulty(currentDifficulty);
        engine.resetRound(sentenceBank.nextSentence());

        suppressTextWatcher = true;
        binding.etTypingInput.setText("");
        suppressTextWatcher = false;

        binding.layoutGameArea.setVisibility(View.VISIBLE);
        binding.layoutSummary.setVisibility(View.GONE);
        binding.btnFinishEndless.setVisibility(
                currentMode == GameMode.ENDLESS ? View.VISIBLE : View.GONE
        );

        binding.tvWpm.setText("0");
        binding.tvAccuracy.setText("100%");
        binding.tvStreak.setText("0");

        if (currentMode.isTimed()) {
            binding.tvTimerLabel.setText(R.string.label_time);
            binding.tvTimerOrLeft.setText(currentMode.getDurationSeconds() + "s");
        } else if (currentMode.hasSentenceGoal()) {
            binding.tvTimerLabel.setText(R.string.label_left);
            binding.tvTimerOrLeft.setText(String.valueOf(currentMode.getTargetSentenceCount()));
        } else {
            binding.tvTimerLabel.setText(R.string.label_time);
            binding.tvTimerOrLeft.setText("0s");
        }

        updateSentenceCounter();
        renderSentenceHighlight();
        focusInputAndShowKeyboard();
    }

    private void finishRound() {
        if (roundFinished) return;
        roundFinished = true;
        cancelTimers();

        int finalWpm = engine.calculateWpm(System.currentTimeMillis());
        int finalAcc = engine.calculateAccuracyPercent();
        int completed = engine.getSentencesCompleted();
        int bestStreak = engine.getBestStreak();

        int previousBest = prefs.getInt(KEY_BEST_WPM, 0);
        boolean isNewBest = finalWpm > previousBest && completed > 0;
        if (isNewBest) {
            prefs.edit().putInt(KEY_BEST_WPM, finalWpm).apply();
            updateBestWpmBadge(finalWpm);
        }

        binding.layoutGameArea.setVisibility(View.GONE);
        binding.layoutSummary.setVisibility(View.VISIBLE);
        binding.tvNewBestBadge.setVisibility(isNewBest ? View.VISIBLE : View.GONE);
        binding.tvSummaryWpm.setText(finalWpm + " WPM");
        binding.tvSummaryDetails.setText(
                "Accuracy: " + finalAcc + "%\nSentences: " + completed + "  |  Best Streak: " + bestStreak
        );

        hideKeyboard();
    }

    private void renderSentenceHighlight() {
        String target = engine.getTargetSentence();
        String typed = engine.getTypedText();

        int green = ContextCompat.getColor(this, R.color.accent_green);
        int red = ContextCompat.getColor(this, R.color.accent_red);
        int redBg = ContextCompat.getColor(this, R.color.accent_red_bg);
        int cyan = ContextCompat.getColor(this, R.color.accent_cyan);
        int muted = ContextCompat.getColor(this, R.color.text_secondary);

        SpannableStringBuilder ssb = new SpannableStringBuilder(target);
        int len = target.length();
        int typedLen = typed.length();

        for (int i = 0; i < len; i++) {
            if (i < typedLen) {
                if (typed.charAt(i) == target.charAt(i)) {
                    ssb.setSpan(new ForegroundColorSpan(green), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else {
                    ssb.setSpan(new ForegroundColorSpan(red), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new BackgroundColorSpan(redBg), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } else if (i == typedLen) {
                ssb.setSpan(new ForegroundColorSpan(cyan), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ssb.setSpan(new UnderlineSpan(), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                ssb.setSpan(new ForegroundColorSpan(muted), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        if (typedLen > len) {
            String extra = typed.substring(len);
            int start = ssb.length();
            ssb.append(extra);
            ssb.setSpan(new ForegroundColorSpan(red), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new BackgroundColorSpan(redBg), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        binding.tvTargetSentence.setText(ssb);
    }

    private void updateSentenceCounter() {
        int currentNumber = engine.getSentencesCompleted() + 1;
        if (currentMode.hasSentenceGoal()) {
            binding.tvSentenceCounter.setText(
                    "Sentence " + currentNumber + " of " + currentMode.getTargetSentenceCount()
            );
        } else {
            binding.tvSentenceCounter.setText("Sentence #" + currentNumber);
        }
    }

    private void updateBestWpmBadge(int bestWpm) {
        binding.tvBestWpm.setText(getString(R.string.best_wpm_format, bestWpm));
    }

    private void updateHapticButton() {
        binding.btnHaptic.setText(hapticEnabled ? R.string.haptic_on : R.string.haptic_off);
        int colorRes = hapticEnabled ? R.color.accent_cyan : R.color.text_muted;
        binding.btnHaptic.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    private void focusInputAndShowKeyboard() {
        binding.etTypingInput.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(binding.etTypingInput, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.etTypingInput.getWindowToken(), 0);
        }
    }

    private void cancelTimers() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        liveUpdateHandler.removeCallbacks(liveWpmRunnable);
    }
}
