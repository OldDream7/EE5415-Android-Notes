package com.example.bmiassignment02;

import android.os.Bundle;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;


public class HistoryActivity extends SupportActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);
        setTitle(R.string.history_title);
        HistoryViewModel viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        findViewById(R.id.month_previous).setOnClickListener(v -> viewModel.moveMonth(-1));

        findViewById(R.id.month_next).setOnClickListener(v -> viewModel.moveMonth(1));

        findViewById(R.id.history_back).setOnClickListener(v -> finish());
        viewModel
                .state()
                .observe(
                        this,
                        state -> {

                            ((TextView) findViewById(R.id.history_month)).setText(state.month);

                            ((ElectricityTrendView) findViewById(R.id.history_chart))
                                    .setData(state.month, state.rows);

                            TextView records = findViewById(R.id.history_records);
                            if (state.loading) records.setText(R.string.history_loading);
                            else if (state.error) records.setText(R.string.history_error);
                            else if (state.rows.isEmpty()) records.setText(R.string.history_empty);
                            else {
                                StringBuilder text =
                                        new StringBuilder(
                                                getString(
                                                        R.string.history_count, state.rows.size()));
                                for (ElectricityHistoryRepository.Entry row : state.rows)
                                    text.append(
                                            String.format(
                                                    Locale.getDefault(),
                                                    getString(R.string.history_row_format),
                                                    row.day,
                                                    row.bill));
                                records.setText(text.toString());
                            }
                        });
    }
}
