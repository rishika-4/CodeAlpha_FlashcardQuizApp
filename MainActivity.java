package com.example.flashcardquizapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView questionText, answerText;
    TextView questionNumber, progressText;

    Button showAnswerButton, nextButton, previousButton;
    Button addButton, editButton, deleteButton;

    ArrayList<Flashcard> flashcards = new ArrayList<>();

    int currentIndex = 0;
    boolean showingAnswer = false;

    static class Flashcard {
        String question;
        String answer;

        Flashcard(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        questionText = findViewById(R.id.questionText);
        answerText = findViewById(R.id.answerText);
        questionNumber = findViewById(R.id.questionNumber);
        progressText = findViewById(R.id.progressText);

        showAnswerButton = findViewById(R.id.showAnswerButton);
        nextButton = findViewById(R.id.nextButton);
        previousButton = findViewById(R.id.previousButton);

        addButton = findViewById(R.id.addButton);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);

        // Sample flashcards
        flashcards.add(new Flashcard(
                "What is the capital of India?",
                "New Delhi"
        ));

        flashcards.add(new Flashcard(
                "Which language is used for Android development?",
                "Java and Kotlin"
        ));

        flashcards.add(new Flashcard(
                "What does DBMS stand for?",
                "Database Management System"
        ));

        flashcards.add(new Flashcard(
                "What is the brain of a computer?",
                "CPU"
        ));

        flashcards.add(new Flashcard(
                "What is Java?",
                "Java is an object-oriented programming language."
        ));

        updateCard();

        // Show Answer / Show Question
        showAnswerButton.setOnClickListener(v -> {

            if (flashcards.isEmpty()) {
                return;
            }

            showingAnswer = !showingAnswer;

            if (showingAnswer) {
                questionText.setVisibility(View.GONE);
                answerText.setVisibility(View.VISIBLE);
                showAnswerButton.setText("Show Question");
            } else {
                questionText.setVisibility(View.VISIBLE);
                answerText.setVisibility(View.GONE);
                showAnswerButton.setText("Show Answer");
            }
        });

        // Next button
        nextButton.setOnClickListener(v -> {

            if (!flashcards.isEmpty()) {
                currentIndex = (currentIndex + 1) % flashcards.size();
                updateCard();
            }
        });

        // Previous button
        previousButton.setOnClickListener(v -> {

            if (!flashcards.isEmpty()) {
                currentIndex = (currentIndex - 1 + flashcards.size())
                        % flashcards.size();
                updateCard();
            }
        });

        // Add flashcard
        addButton.setOnClickListener(v -> showAddDialog());

        // Edit flashcard
        editButton.setOnClickListener(v -> showEditDialog());

        // Delete flashcard
        deleteButton.setOnClickListener(v -> showDeleteDialog());
    }

    // Update the displayed flashcard
    private void updateCard() {

        showingAnswer = false;

        questionText.setVisibility(View.VISIBLE);
        answerText.setVisibility(View.GONE);

        showAnswerButton.setText("Show Answer");

        if (flashcards.isEmpty()) {

            questionNumber.setText("NO FLASHCARDS");
            progressText.setText("0 of 0");

            questionText.setText("No flashcards yet. Tap Add Flashcard!");
            answerText.setText("");

            showAnswerButton.setEnabled(false);
            nextButton.setEnabled(false);
            previousButton.setEnabled(false);
            editButton.setEnabled(false);
            deleteButton.setEnabled(false);

            return;
        }

        Flashcard card = flashcards.get(currentIndex);

        questionText.setText(card.question);
        answerText.setText(card.answer);

        questionNumber.setText("QUESTION " + (currentIndex + 1));

        progressText.setText(
                (currentIndex + 1) + " of " + flashcards.size()
        );

        showAnswerButton.setEnabled(true);
        nextButton.setEnabled(true);
        previousButton.setEnabled(true);
        editButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    // Add flashcard dialog
    private void showAddDialog() {

        LinearLayout layout = createInputLayout();

        EditText questionInput = createInput("Enter question");
        EditText answerInput = createInput("Enter answer");

        layout.addView(questionInput);
        layout.addView(answerInput);

        new AlertDialog.Builder(this)
                .setTitle("Add Flashcard")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String question = questionInput.getText().toString().trim();
                    String answer = answerInput.getText().toString().trim();

                    if (question.isEmpty() || answer.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter both question and answer",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    flashcards.add(new Flashcard(question, answer));

                    currentIndex = flashcards.size() - 1;

                    updateCard();

                    Toast.makeText(this,
                            "Flashcard added successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Edit flashcard dialog
    private void showEditDialog() {

        if (flashcards.isEmpty()) {
            return;
        }

        Flashcard card = flashcards.get(currentIndex);

        LinearLayout layout = createInputLayout();

        EditText questionInput = createInput("Enter question");
        EditText answerInput = createInput("Enter answer");

        questionInput.setText(card.question);
        answerInput.setText(card.answer);

        layout.addView(questionInput);
        layout.addView(answerInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit Flashcard")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String question = questionInput.getText().toString().trim();
                    String answer = answerInput.getText().toString().trim();

                    if (question.isEmpty() || answer.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter both question and answer",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    card.question = question;
                    card.answer = answer;

                    updateCard();

                    Toast.makeText(this,
                            "Flashcard updated successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Delete flashcard dialog
    private void showDeleteDialog() {

        if (flashcards.isEmpty()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Flashcard")
                .setMessage("Are you sure you want to delete this flashcard?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    flashcards.remove(currentIndex);

                    if (currentIndex >= flashcards.size()) {
                        currentIndex = flashcards.size() - 1;
                    }

                    updateCard();

                    Toast.makeText(this,
                            "Flashcard deleted successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Create dialog layout
    private LinearLayout createInputLayout() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(20);

        layout.setPadding(padding, padding, padding, padding);

        return layout;
    }

    // Create text input
    private EditText createInput(String hint) {

        EditText input = new EditText(this);

        input.setHint(hint);
        input.setSingleLine(false);
        input.setMinLines(1);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(12);

        input.setLayoutParams(params);

        return input;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
