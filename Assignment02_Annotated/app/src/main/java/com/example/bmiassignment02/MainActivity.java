package com.example.bmiassignment02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText heightEditText;
    EditText weightEditText;
    EditText ageEditText;

    RadioGroup genderRadioGroup;
    RadioButton maleRadioButton;
    RadioButton femaleRadioButton;

    Button calculateButton;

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

        calculateButton.setOnClickListener(v -> {

            String heightStr = heightEditText.getText().toString().trim();
            String weightStr = weightEditText.getText().toString().trim();
            String ageStr = ageEditText.getText().toString().trim();

            if (heightStr.isEmpty() ||
                    weightStr.isEmpty() ||
                    ageStr.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter height, weight and age",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (genderRadioGroup.getCheckedRadioButtonId() == -1) {

                Toast.makeText(
                        MainActivity.this,
                        "Please select gender",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            double height;
            double weight;
            int age;

            try {
                height = Double.parseDouble(heightStr);
                weight = Double.parseDouble(weightStr);
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter valid numbers",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (height <= 0 || weight <= 0 || age <= 0) {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter positive values",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (age <= 18 && age < 6) {

                Toast.makeText(
                        MainActivity.this,
                        "The child BMI chart supports ages 6 to 18",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            double heightInMeters = height / 100.0;
            double bmi =
                    weight / (heightInMeters * heightInMeters);

            String gender;

            if (maleRadioButton.isChecked()) {
                gender = "Male";
            } else {
                gender = "Female";
            }

            Intent intent =
                    new Intent(MainActivity.this, ReportActivity.class);

            intent.putExtra("BMI", bmi);
            intent.putExtra("AGE", age);
            intent.putExtra("GENDER", gender);

            startActivity(intent);
        });
    }
}
