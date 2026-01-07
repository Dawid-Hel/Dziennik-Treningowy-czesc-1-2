package com.example.lista__formularz;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;


import java.time.LocalDate;

public class AddTrainingActivity extends AppCompatActivity {

    private EditText editName, editReps, editDurationTime;
    private Button buttonSave,buttonCancel;
    private Spinner spinnerDifficulty;
    private TrainingDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_training);

        dbHelper = new TrainingDbHelper(this);

        editName = findViewById(R.id.editExerciseName);
        editReps = findViewById(R.id.editRepsCount);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);
        spinnerDifficulty = findViewById(R.id.spinner);

        editDurationTime = findViewById(R.id.editDuration);

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTraining();
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.difficulty,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDifficulty.setAdapter(adapter);
    }

    private void saveTraining() {
        String name = editName.getText().toString().trim();
        String repsString = editReps.getText().toString().trim();
        String durationString = editDurationTime.getText().toString().trim();

        // Walidacja
        if (name.isEmpty() || repsString.isEmpty() || durationString.isEmpty()) {
            Toast.makeText(this, "Uzupełnij wszystkie pola", Toast.LENGTH_SHORT).show();
            return;
        }

        int reps = Integer.parseInt(repsString);
        int duration = Integer.parseInt(durationString);

        if (reps <= 0) {
            Toast.makeText(this, "Liczba powtórzeń nie może być równa lub mniejsza od zera", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = LocalDate.now().toString();
        String difficulty = spinnerDifficulty.getSelectedItem().toString();

        // Zapis do bazy
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TrainingDbHelper.COLUMN_NAME, name);
        values.put(TrainingDbHelper.COLUMN_REPS, reps);
        values.put(TrainingDbHelper.COLUMN_DURATION, duration);
        values.put(TrainingDbHelper.COLUMN_DATE, currentDate);
        values.put(TrainingDbHelper.COLUMN_DIFFICULTY, difficulty);

        long newRowId = db.insert(TrainingDbHelper.TABLE_NAME, null, values);

        if (newRowId == -1) {
            Toast.makeText(this, "Błąd zapisu", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Trening zapisany " + currentDate, Toast.LENGTH_SHORT).show();
            finish(); // Zamyka aktywność i wraca do poprzedniej
        }
    }
}