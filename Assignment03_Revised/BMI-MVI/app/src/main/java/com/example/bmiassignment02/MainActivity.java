package com.example.bmiassignment02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.lifecycle.ViewModelProvider;

public class MainActivity extends SupportActivity {

    EditText heightEditText;
    EditText weightEditText;
    EditText ageEditText;

    RadioGroup genderRadioGroup;
    RadioButton maleRadioButton;
    RadioButton femaleRadioButton;

    Button calculateButton;

    private BmiStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        heightEditText = findViewById(R.id.heightEditText);
        weightEditText = findViewById(R.id.weightEditText);
        ageEditText = findViewById(R.id.ageEditText);

        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        maleRadioButton = findViewById(R.id.maleRadioButton);
        femaleRadioButton = findViewById(R.id.femaleRadioButton);

        calculateButton = findViewById(R.id.calculateButton);

        store = new ViewModelProvider(this).get(BmiStore.class);
        store.state()
                .observe(
                        this,
                        state -> {
                            if (state.result != null) {
                                store.dispatch(BmiIntent.consume());
                                showCalculation(state.result);
                            }
                        });

        calculateButton.setOnClickListener(
                v -> {

                    String heightStr = heightEditText.getText().toString().trim();
                    String weightStr = weightEditText.getText().toString().trim();
                    String ageStr = ageEditText.getText().toString().trim();
                    String gender =
                            genderRadioGroup.getCheckedRadioButtonId() == -1
                                    ? null
                                    : maleRadioButton.isChecked() ? "Male" : "Female";
                    store.dispatch(BmiIntent.submit(heightStr, weightStr, ageStr, gender));
                });
    }

    public void showCalculation(BmiCalculator.Calculation result) {
        if (result.error != 0) {
            Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MainActivity.this, ReportActivity.class);

        intent.putExtra("BMI", result.bmi);
        intent.putExtra("AGE", result.age);
        intent.putExtra("GENDER", result.gender);
        startActivity(intent);
    }
}
