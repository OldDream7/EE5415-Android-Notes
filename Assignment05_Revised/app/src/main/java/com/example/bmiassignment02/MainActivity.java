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

    private BmiViewModel viewModel;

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

        viewModel = new ViewModelProvider(this).get(BmiViewModel.class);

        viewModel
                .saveError()
                .observe(
                        this,
                        failed -> {
                            if (Boolean.TRUE.equals(failed)) {
                                viewModel.consumeError();
                                Toast.makeText(this, R.string.history_error, Toast.LENGTH_LONG)
                                        .show();
                            }
                        });
        restoreInputPreferences();
        viewModel
                .result()
                .observe(
                        this,
                        result -> {
                            if (result != null) {
                                viewModel.consume();
                                showCalculation(result);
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
                    viewModel.calculate(heightStr, weightStr, ageStr, gender);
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

    private void restoreInputPreferences() {
        android.content.SharedPreferences preferences =
                getSharedPreferences("bmi_inputs", MODE_PRIVATE);
        heightEditText.setText(preferences.getString("height", ""));
        weightEditText.setText(preferences.getString("weight", ""));
        ageEditText.setText(preferences.getString("age", ""));
        String gender = preferences.getString("gender", "");
        if (gender.equals("Male")) maleRadioButton.setChecked(true);
        else if (gender.equals("Female")) femaleRadioButton.setChecked(true);
    }

    @Override
    protected void onPause() {

        getSharedPreferences("bmi_inputs", MODE_PRIVATE)
                .edit()
                .putString("height", heightEditText.getText().toString())
                .putString("weight", weightEditText.getText().toString())
                .putString("age", ageEditText.getText().toString())
                .putString(
                        "gender",
                        maleRadioButton.isChecked()
                                ? "Male"
                                : femaleRadioButton.isChecked() ? "Female" : "")
                .apply();
        super.onPause();
    }
}
