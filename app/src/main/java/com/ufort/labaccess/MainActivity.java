package com.ufort.labaccess;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class MainActivity extends AppCompatActivity {

    // UI Components
    private EditText editTextStudentNumber;
    private Button buttonVerify;
    private CardView cardResult;
    private TextView textViewStatus;
    private TextView textViewStudentInfo;
    private LinearLayout layoutResult;

    // Database
    private AppDatabase database;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Constants
    private static final int MAX_STUDENT_NUMBER_LENGTH = 12;
    private static final String COLOR_GRANTED = "#1B5E20";  // Dark green
    private static final String COLOR_DENIED  = "#B71C1C";  // Dark red
    private static final String COLOR_CARD_GRANTED = "#E8F5E9"; // Light green
    private static final String COLOR_CARD_DENIED  = "#FFEBEE"; // Light red

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialise the database
        database = AppDatabase.getInstance(this);

        // Bind UI components
        editTextStudentNumber = findViewById(R.id.editTextStudentNumber);
        buttonVerify          = findViewById(R.id.buttonVerify);
        cardResult            = findViewById(R.id.cardResult);
        textViewStatus        = findViewById(R.id.textViewStatus);
        textViewStudentInfo   = findViewById(R.id.textViewStudentInfo);
        layoutResult          = findViewById(R.id.layoutResult);

        // Configure the input field: numeric only, max length
        editTextStudentNumber.setInputType(InputType.TYPE_CLASS_NUMBER);
        editTextStudentNumber.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(MAX_STUDENT_NUMBER_LENGTH)
        });

        // Allow pressing the keyboard "Done" action to trigger verification
        editTextStudentNumber.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verifyStudent();
                return true;
            }
            return false;
        });

        // VERIFY button click listener
        buttonVerify.setOnClickListener(v -> verifyStudent());
    }
    private void verifyStudent() {
        String studentNumber = editTextStudentNumber.getText().toString().trim();

        // --- Input Validation ---
        if (studentNumber.isEmpty()) {
            showToast("Please enter a student number.");
            return;
        }

        if (studentNumber.length() < 5) {
            showToast("Student number is too short. Please check and try again.");
            return;
        }

        // Disable the button to prevent rapid repeated presses
        buttonVerify.setEnabled(false);
        buttonVerify.setText("Checking...");

        // --- Database Query (must run on a background thread) ---
        executorService.execute(() -> {
            Student student = database.studentDao().findByStudentNumber(studentNumber);

            // Update UI on the main thread
            runOnUiThread(() -> {
                buttonVerify.setEnabled(true);
                buttonVerify.setText("VERIFY");

                if (student != null && student.isAccessAllowed()) {
                    showAccessGranted(student);
                } else {
                    showAccessDenied(studentNumber);
                }
            });
        });
    }
    private void showAccessGranted(Student student) {
        cardResult.setVisibility(View.VISIBLE);
        cardResult.setCardBackgroundColor(Color.parseColor(COLOR_CARD_GRANTED));

        textViewStatus.setText("ACCESS GRANTED");
        textViewStatus.setTextColor(Color.parseColor(COLOR_GRANTED));

        String info = "Student Number: " + student.getStudentNumber();
        if (student.getStudentName() != null && !student.getStudentName().isEmpty()) {
            info += "\nStudent Name:   " + student.getStudentName();
        }
        textViewStudentInfo.setText(info);
        textViewStudentInfo.setTextColor(Color.parseColor(COLOR_GRANTED));
        textViewStudentInfo.setVisibility(View.VISIBLE);
    }
    private void showAccessDenied(String studentNumber) {
        cardResult.setVisibility(View.VISIBLE);
        cardResult.setCardBackgroundColor(Color.parseColor(COLOR_CARD_DENIED));

        textViewStatus.setText("ACCESS DENIED");
        textViewStatus.setTextColor(Color.parseColor(COLOR_DENIED));

        textViewStudentInfo.setText("Student number " + studentNumber + " is not in the approved database.");
        textViewStudentInfo.setTextColor(Color.parseColor(COLOR_DENIED));
        textViewStudentInfo.setVisibility(View.VISIBLE);
    }
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
