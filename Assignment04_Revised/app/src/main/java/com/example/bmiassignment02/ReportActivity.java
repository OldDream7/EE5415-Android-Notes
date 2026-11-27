package com.example.bmiassignment02;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

public class ReportActivity extends SupportActivity {

    private double bmi;
    private int age;
    private String gender;
    private boolean chinese;
    private ReportAdviceViewModel adviceModel;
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

        bmi = getIntent().getDoubleExtra("BMI", 0);
        age = getIntent().getIntExtra("AGE", 0);
        gender = getIntent().getStringExtra("GENDER");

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
        setupAdvice();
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

    private void setupAdvice() {
        chinese = "zh".equals(getResources().getConfiguration().locale.getLanguage());
        adviceModel = new ViewModelProvider(this).get(ReportAdviceViewModel.class);
        TextView text = findViewById(R.id.advice_text);
        Button request = findViewById(R.id.advice_request);
        ProgressBar progress = findViewById(R.id.advice_progress);
        request.setOnClickListener(
                v -> {
                    if (adviceModel.hasKey()) {
                        adviceModel.load(bmi, age, gender, chinese);
                    } else {
                        showKeyDialog();
                    }
                });
        adviceModel.onLanguageChanged(bmi, age, gender, chinese);

        adviceModel
                .state()
                .observe(
                        this,
                        state -> {
                            progress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
                            request.setEnabled(!state.loading);
                            request.setText(
                                    state.advice == null
                                            ? R.string.advice_request
                                            : R.string.advice_refresh);
                            if (state.advice == null) {
                                text.setText(state.message);
                            } else {
                                text.setText(state.advice);
                            }
                        });
    }

    private void showKeyDialog() {
        EditText input = new EditText(this);
        input.setHint(R.string.advice_key);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        FrameLayout frame = new FrameLayout(this);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        frame.setPadding(padding, 0, padding, 0);
        frame.addView(input);
        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(R.string.advice_key)
                        .setMessage(R.string.advice_key_description)
                        .setView(frame)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.advice_request, null)
                        .create();
        dialog.setOnShowListener(
                d ->
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                .setOnClickListener(
                                        v -> {
                                            String key = input.getText().toString().trim();
                                            if (key.isEmpty()
                                                    || key.indexOf('\r') >= 0
                                                    || key.indexOf('\n') >= 0) {
                                                input.setError(
                                                        getString(R.string.advice_key_required));
                                                return;
                                            }
                                            adviceModel.setApiKey(key);
                                            dialog.dismiss();
                                            adviceModel.load(bmi, age, gender, chinese);
                                        }));
        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        menu.add(Menu.NONE, R.id.menu_advice_key, Menu.NONE, R.string.advice_change_key);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_advice_key) {
            showKeyDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
