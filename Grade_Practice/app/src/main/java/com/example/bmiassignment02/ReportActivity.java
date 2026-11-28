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

    private double assignmentScore, midtermScore, finalScore, total;
    private String summary;
    private boolean chinese;
    private ReportAdviceViewModel adviceModel;
    TextView resultTextView;
    TextView infoTextView;
    TextView categoryTextView;
    TextView warningTextView;
    Button backButton;

    android.view.View reportRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_report);


        resultTextView = findViewById(R.id.resultTextView);

        infoTextView = findViewById(R.id.infoTextView);

        categoryTextView = findViewById(R.id.categoryTextView);

        warningTextView = findViewById(R.id.warningTextView);

        backButton = findViewById(R.id.backButton);

        reportRoot = findViewById(R.id.reportRoot);

        setTitle(R.string.app_name);
        assignmentScore=getIntent().getDoubleExtra("ASSIGNMENT",0.0);
        midtermScore=getIntent().getDoubleExtra("MIDTERM",0.0);
        finalScore=getIntent().getDoubleExtra("FINAL",0.0);
        total=getIntent().getDoubleExtra("TOTAL",0.0);
        resultTextView.setText(getString(R.string.result_value,total));
        infoTextView.setText(getString(R.string.info_value,assignmentScore,midtermScore,finalScore));
        String grade=GradeCalculator.grade(total);
        categoryTextView.setText(getString(R.string.category_value,grade));
        boolean warning=total<50;
        reportRoot.setBackgroundColor(warning?Color.rgb(255,235,235):Color.WHITE);
        categoryTextView.setTextColor(warning?Color.rgb(180,0,0):Color.rgb(40,120,40));
        warningTextView.setText(warning?R.string.warning_message:R.string.complete_message);
        summary=String.format(Locale.US,"Assignment: %.2f; Midterm: %.2f; Final exam: %.2f; Total: %.2f; Grade: %s",
                assignmentScore,midtermScore,finalScore,total,grade);

        registerForContextMenu(resultTextView);
        backButton.setOnClickListener(v -> finish());
        setupAdvice();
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
                                    resultTextView.getText() + "\n" + categoryTextView.getText()));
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
                        adviceModel.load(summary, chinese);
                    } else {
                        showKeyDialog();
                    }
                });
        adviceModel.onLanguageChanged(summary, chinese);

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
                                            adviceModel.load(summary, chinese);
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
