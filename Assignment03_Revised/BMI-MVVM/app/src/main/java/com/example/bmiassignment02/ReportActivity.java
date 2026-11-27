package com.example.bmiassignment02;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.util.Locale;

public class ReportActivity extends SupportActivity {

    TextView bmiTextView;
    TextView infoTextView;
    TextView categoryTextView;
    TextView warningTextView;
    Button backButton;

    android.view.View reportRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        bmiTextView = findViewById(R.id.bmiTextView);
        infoTextView = findViewById(R.id.infoTextView);
        categoryTextView = findViewById(R.id.categoryTextView);
        warningTextView = findViewById(R.id.warningTextView);
        backButton = findViewById(R.id.backButton);
        reportRoot = findViewById(R.id.reportRoot);

        double bmi = getIntent().getDoubleExtra("BMI", 0);
        int age = getIntent().getIntExtra("AGE", 0);
        String gender = getIntent().getStringExtra("GENDER");

        bmiTextView.setText(String.format(Locale.getDefault(), "BMI: %.2f", bmi));

        infoTextView.setText(
                getString(
                        R.string.info_value,
                        age,
                        getString("Male".equals(gender) ? R.string.male : R.string.female)));

        String category;

        if (age > 18) {

            category = BmiCalculator.getAdultCategory(bmi);

        } else {

            double roundedBmi = Math.round(bmi * 10.0) / 10.0;

            category = BmiCalculator.getChildCategory(age, gender, roundedBmi);
        }

        categoryTextView.setText(categoryResource(category));

        applyResultStyle(category);

        registerForContextMenu(bmiTextView);
        backButton.setOnClickListener(v -> finish());
    }

    private void applyResultStyle(String category) {

        if (category.equals("Severely Underweight") || category.equals("Severely Overweight")) {

            reportRoot.setBackgroundColor(Color.rgb(255, 235, 235));

            categoryTextView.setTextColor(Color.rgb(180, 0, 0));

            warningTextView.setTextColor(Color.rgb(180, 0, 0));

            warningTextView.setText(getString(R.string.warning_message));

        } else {

            reportRoot.setBackgroundColor(Color.WHITE);

            categoryTextView.setTextColor(Color.BLACK);

            warningTextView.setTextColor(Color.rgb(40, 120, 40));

            warningTextView.setText(getString(R.string.complete_message));
        }
    }

    private int categoryResource(String category) {
        switch (category) {
            case "Underweight":
                return R.string.underweight;
            case "Normal Range":
                return R.string.normal;
            case "Overweight":
                return R.string.overweight;
            case "Obese":
                return R.string.obese;
            case "Severely Underweight":
                return R.string.severe_under;
            case "Acceptable Weight":
                return R.string.acceptable;
            case "Severely Overweight":
                return R.string.severe_over;
            default:
                return R.string.unsupported;
        }
    }

    @Override
    public void onCreateContextMenu(
            android.view.ContextMenu menu,
            android.view.View view,
            android.view.ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, view, info);
        getMenuInflater().inflate(R.menu.report_context, menu);
    }

    @Override
    public boolean onContextItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.context_copy) {
            ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(
                            android.content.ClipData.newPlainText(
                                    getString(R.string.report_title),
                                    bmiTextView.getText() + "\n" + categoryTextView.getText()));
            android.widget.Toast.makeText(this, R.string.copied, android.widget.Toast.LENGTH_SHORT)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
