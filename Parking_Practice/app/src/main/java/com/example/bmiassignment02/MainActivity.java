package com.example.bmiassignment02;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;


public class MainActivity extends SupportActivity {
    private EditText minutesEditText;
    private RadioGroup vehicleRadioGroup;
    private RadioButton smallRadioButton, largeRadioButton;
    private ParkingViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        minutesEditText = findViewById(R.id.minutesEditText);

        vehicleRadioGroup = findViewById(R.id.vehicleRadioGroup);

        smallRadioButton = findViewById(R.id.smallRadioButton);

        largeRadioButton = findViewById(R.id.largeRadioButton);

        Button calculateButton = findViewById(R.id.calculateButton);
        viewModel = new ViewModelProvider(this).get(ParkingViewModel.class);
        restoreInputPreferences();
        viewModel.saveError().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                viewModel.consumeError();
                Toast.makeText(this, R.string.history_error, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.result().observe(this, result -> {
            if (result != null) {
                viewModel.consume();
                showCalculation(result);
            }
        });
        calculateButton.setOnClickListener(v -> {
            String text = minutesEditText.getText().toString().trim();
            String type = selectedVehicle();
            viewModel.calculate(text, type);
        });
    }

    private String selectedVehicle() {
        if (vehicleRadioGroup.getCheckedRadioButtonId() == -1) return null;
        return smallRadioButton.isChecked() ? ParkingCalculator.SMALL : ParkingCalculator.LARGE;
    }

    private void showCalculation(ParkingCalculator.Calculation result) {
        if (result.error != 0) {
            Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ReportActivity.class);
        intent.putExtra("MINUTES", result.minutes);
        intent.putExtra("VEHICLE_TYPE", result.vehicleType);
        intent.putExtra("FEE", result.fee);
        startActivity(intent);
    }

    private void restoreInputPreferences() {
        SharedPreferences p = getSharedPreferences("parking_inputs", MODE_PRIVATE);
        minutesEditText.setText(p.getString("minutes", ""));
        String type = p.getString("vehicle_type", "");
        if (ParkingCalculator.SMALL.equals(type)) smallRadioButton.setChecked(true);
        else if (ParkingCalculator.LARGE.equals(type)) largeRadioButton.setChecked(true);
    }

    @Override
    protected void onPause() {
        getSharedPreferences("parking_inputs", MODE_PRIVATE).edit()
                .putString("minutes", minutesEditText.getText().toString())
                .putString("vehicle_type", selectedVehicle() == null ? "" : selectedVehicle())
                .apply();
        super.onPause();
    }
}
