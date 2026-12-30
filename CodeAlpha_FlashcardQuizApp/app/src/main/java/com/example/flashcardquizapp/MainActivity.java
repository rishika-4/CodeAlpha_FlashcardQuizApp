package com.example.flashcardquizapp;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static class Flashcard {
        String question;
        String answer;

        Flashcard(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }

    private final ArrayList<Flashcard> flashcards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean answerVisible = false;

    private TextView questionNumberText;
    private TextView questionText;
    private TextView answerText;
    private Button showAnswerButton;
    private Button previousButton;
    private Button nextButton;
    private Button addButton;
    private Button editButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        questionNumberText = findViewById(R.id.questionNumberText);
        questionText = findViewById(R.id.questionText);
        answerText = findViewById(R.id.answerText);
        showAnswerButton = findViewById(R.id.showAnswerButton);
        previousButton = findViewById(R.id.previousButton);
        nextButton = findViewById(R.id.nextButton);
        addButton = findViewById(R.id.addButton);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);

        addSampleCards();
        updateCard();

        showAnswerButton.setOnClickListener(v -> {
            answerVisible = !answerVisible;
            updateCard();
        });

        previousButton.setOnClickListener(v -> {
            if (flashcards.isEmpty()) return;
            currentIndex = (currentIndex - 1 + flashcards.size()) % flashcards.size();
            answerVisible = false;
            updateCard();
        });

        nextButton.setOnClickListener(v -> {
            if (flashcards.isEmpty()) return;
            currentIndex = (currentIndex + 1) % flashcards.size();
            answerVisible = false;
            updateCard();
        });

        addButton.setOnClickListener(v -> showFlashcardDialog(false));
        editButton.setOnClickListener(v -> {
            if (!flashcards.isEmpty()) showFlashcardDialog(true);
        });
        deleteButton.setOnClickListener(v -> deleteCurrentCard());
    }

    private void addSampleCards() {
        flashcards.add(new Flashcard("What is the capital of India?", "New Delhi"));
        flashcards.add(new Flashcard("Which languages are commonly used for Android development?", "Java and Kotlin"));
        flashcards.add(new Flashcard("What does DBMS stand for?", "Database Management System"));
        flashcards.add(new Flashcard("What is the brain of a computer?", "CPU"));
        flashcards.add(new Flashcard("What type of programming language is Java?", "An object-oriented programming language"));
    }

    private void updateCard() {
        boolean hasCards = !flashcards.isEmpty();

        if (!hasCards) {
            questionNumberText.setText("No flashcards");
            questionText.setText("Add a flashcard to get started.");
            answerText.setVisibility(View.GONE);
            showAnswerButton.setEnabled(false);
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            editButton.setEnabled(false);
            deleteButton.setEnabled(false);
            return;
        }

        Flashcard card = flashcards.get(currentIndex);
        questionNumberText.setText("Question " + (currentIndex + 1) + " of " + flashcards.size());
        questionText.setText(card.question);
        answerText.setText(card.answer);
        answerText.setVisibility(answerVisible ? View.VISIBLE : View.GONE);
        showAnswerButton.setText(answerVisible ? "Hide Answer" : "Show Answer");
        showAnswerButton.setEnabled(true);
        previousButton.setEnabled(true);
        nextButton.setEnabled(true);
        editButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void showFlashcardDialog(boolean editing) {
        EditText questionInput = new EditText(this);
        questionInput.setHint("Enter question");
        questionInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        questionInput.setMinLines(2);

        EditText answerInput = new EditText(this);
        answerInput.setHint("Enter answer");
        answerInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        answerInput.setMinLines(2);

        if (editing && !flashcards.isEmpty()) {
            questionInput.setText(flashcards.get(currentIndex).question);
            answerInput.setText(flashcards.get(currentIndex).answer);
        }

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding / 2, padding, 0);
        layout.addView(questionInput);
        layout.addView(answerInput);

        new AlertDialog.Builder(this)
                .setTitle(editing ? "Edit Flashcard" : "Add Flashcard")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(editing ? "Save" : "Add", (dialog, which) -> {
                    String question = questionInput.getText().toString().trim();
                    String answer = answerInput.getText().toString().trim();

                    if (question.isEmpty() || answer.isEmpty()) {
                        Toast.makeText(this, "Please enter both question and answer.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (editing) {
                        flashcards.get(currentIndex).question = question;
                        flashcards.get(currentIndex).answer = answer;
                    } else {
                        flashcards.add(new Flashcard(question, answer));
                        currentIndex = flashcards.size() - 1;
                    }

                    answerVisible = false;
                    updateCard();
                })
                .show();
    }

    private void deleteCurrentCard() {
        if (flashcards.isEmpty()) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Flashcard")
                .setMessage("Are you sure you want to delete this flashcard?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    flashcards.remove(currentIndex);
                    if (currentIndex >= flashcards.size()) {
                        currentIndex = Math.max(0, flashcards.size() - 1);
                    }
                    answerVisible = false;
                    updateCard();
                })
                .show();
    }
}
