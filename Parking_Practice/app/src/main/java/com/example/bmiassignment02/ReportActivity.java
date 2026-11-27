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

/** 结果页：收费报告、长按复制、可选网络建议。核心收费不依赖 API。 */
public class ReportActivity extends SupportActivity {

    private double fee; // 本例结果为费用。
    private int minutes;
    private String vehicleType;
    private boolean chinese;
    private ReportAdviceViewModel adviceModel;
    TextView feeTextView;
    TextView infoTextView;
    TextView categoryTextView;
    TextView warningTextView;
    Button backButton;

    android.view.View reportRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 设置当前页面布局；横屏自动匹配同名资源。
        setContentView(R.layout.activity_report);

        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        feeTextView = findViewById(R.id.feeTextView);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        infoTextView = findViewById(R.id.infoTextView);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        categoryTextView = findViewById(R.id.categoryTextView);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        warningTextView = findViewById(R.id.warningTextView);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        backButton = findViewById(R.id.backButton);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        reportRoot = findViewById(R.id.reportRoot);

        minutes = getIntent().getIntExtra("MINUTES", 0); // 与 Main 的 int 发送端配对。
        vehicleType = getIntent().getStringExtra("VEHICLE_TYPE");
        fee = getIntent().getDoubleExtra("FEE", 0.0); // key 和类型都要一致。
        feeTextView.setText(getString(R.string.fee_value, fee));
        infoTextView.setText(getString(R.string.info_value, minutes,
                getString(ParkingCalculator.LARGE.equals(vehicleType) ? R.string.large : R.string.small)));
        boolean free = fee == 0.0;
        categoryTextView.setText(free ? R.string.free_category : R.string.paid_category);
        reportRoot.setBackgroundColor(Color.WHITE);
        categoryTextView.setTextColor(free ? Color.rgb(40, 120, 40) : Color.rgb(0, 80, 180));
        warningTextView.setText(R.string.practice_notice); // 清楚标明这是练习规则。

        registerForContextMenu(feeTextView);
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
                                    feeTextView.getText() + "\n" + categoryTextView.getText()));
            android.widget.Toast.makeText(this, R.string.copied, android.widget.Toast.LENGTH_SHORT)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // 与 AS5 相同：观察请求状态，主线程显示加载、成功或失败。
    private void setupAdvice() {
        chinese = "zh".equals(getResources().getConfiguration().locale.getLanguage());
        adviceModel = new ViewModelProvider(this).get(ReportAdviceViewModel.class);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        TextView text = findViewById(R.id.advice_text);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        Button request = findViewById(R.id.advice_request);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        ProgressBar progress = findViewById(R.id.advice_progress);
        request.setOnClickListener(
                v -> {
                    if (adviceModel.hasKey()) {
                        adviceModel.load(minutes, vehicleType, fee, chinese);
                    } else {
                        showKeyDialog();
                    }
                });
        adviceModel.onLanguageChanged(minutes, vehicleType, fee, chinese);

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

    // Key 只交给本次报告的 ViewModel，不写入配置、数据库或 GitHub。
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
                                            adviceModel.load(minutes, vehicleType, fee, chinese);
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
