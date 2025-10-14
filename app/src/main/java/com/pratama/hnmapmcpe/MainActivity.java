package com.pratama.hnmapmcpe;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

public class MainActivity extends AppCompatActivity {

    private AppCompatEditText inputText;
    private AppCompatButton btnCheck, btnShare, btnCopy, btnReset;
    private TextView textScore, textSuggestion, textResultLabel;
    private LinearLayout actionButtons;
    private CardView resultCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        btnCheck = findViewById(R.id.btnCheck);
        btnShare = findViewById(R.id.btnShare);
        btnCopy = findViewById(R.id.btnCopy);
        btnReset = findViewById(R.id.btnReset);
        textScore = findViewById(R.id.textScore);
        textSuggestion = findViewById(R.id.textSuggestion);
        textResultLabel = findViewById(R.id.textResultLabel);
        actionButtons = findViewById(R.id.actionButtons);
        resultCard = findViewById(R.id.resultCard);

        btnShare.setVisibility(View.GONE);
        btnCopy.setVisibility(View.GONE);

        btnCheck.setOnClickListener(v -> {
            String text = inputText.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Please enter some text.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Dummy readability algorithm for demonstration
            int wordCount = text.split("\\s+").length;
            int sentenceCount = Math.max(1, text.split("[.!?]").length);
            int syllableCount = countSyllables(text);

            // Flesch Reading Ease formula (simplified)
            double score = 206.835 - 1.015 * ((double) wordCount / sentenceCount) - 84.6 * ((double) syllableCount / wordCount);
            String readability;
            if (score >= 90) readability = "Very Easy";
            else if (score >= 80) readability = "Easy";
            else if (score >= 70) readability = "Fairly Easy";
            else if (score >= 60) readability = "Standard";
            else if (score >= 50) readability = "Fairly Difficult";
            else if (score >= 30) readability = "Difficult";
            else readability = "Very Confusing";

            textScore.setText(String.format("Score: %.1f (%s)", score, readability));

            String suggestion = "";
            if (score < 60) {
                suggestion = "Try to use simpler words and shorter sentences.";
            } else {
                suggestion = "Your text is easy to read!";
            }
            textSuggestion.setText(suggestion);

            btnShare.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
        });

        btnShare.setOnClickListener(v -> {
            String scoreText = textScore.getText().toString();
            String suggestionText = textSuggestion.getText().toString();
            String result = scoreText + "\n" + suggestionText;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share result"));
        });

        btnCopy.setOnClickListener(v -> {
            String scoreText = textScore.getText().toString();
            String suggestionText = textSuggestion.getText().toString();
            String result = scoreText + "\n" + suggestionText;
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("ReadEase Result", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show();
        });

        btnReset.setOnClickListener(v -> {
            inputText.setText("");
            textScore.setText("");
            textSuggestion.setText("");
            btnShare.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
        });
    }

    // Basic syllable counter
    private int countSyllables(String text) {
        String[] words = text.split("\\s+");
        int syllables = 0;
        for (String word : words) {
            syllables += countSyllablesInWord(word);
        }
        return syllables;
    }

    // Simple English syllable estimation
    private int countSyllablesInWord(String word) {
        word = word.toLowerCase().replaceAll("[^a-z]", "");
        if (word.length() == 0) return 0;
        String vowels = "aeiouy";
        boolean prevVowel = false;
        int count = 0;
        for (char c : word.toCharArray()) {
            boolean isVowel = vowels.indexOf(c) >= 0;
            if (isVowel && !prevVowel) {
                count++;
            }
            prevVowel = isVowel;
        }
        if (word.endsWith("e") && count > 1) count--;
        return count > 0 ? count : 1;
    }
}