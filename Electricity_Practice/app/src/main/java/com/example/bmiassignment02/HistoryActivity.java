package com.example.bmiassignment02;

import android.os.Bundle;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

/** 历史页面：同一份 rows 同时交给文字列表和折线图，避免显示不一致。 */
public class HistoryActivity extends SupportActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 设置当前页面布局；横屏自动匹配同名资源。
        setContentView(R.layout.activity_history);
        setTitle(R.string.history_title);
        HistoryViewModel viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        findViewById(R.id.month_previous).setOnClickListener(v -> viewModel.moveMonth(-1));
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        findViewById(R.id.month_next).setOnClickListener(v -> viewModel.moveMonth(1));
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        findViewById(R.id.history_back).setOnClickListener(v -> finish());
        viewModel
                .state()
                .observe(
                        this,
                        state -> {
                            // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
                            ((TextView) findViewById(R.id.history_month)).setText(state.month);
                            // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
                            ((ElectricityTrendView) findViewById(R.id.history_chart))
                                    .setData(state.month, state.rows);
                            // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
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
