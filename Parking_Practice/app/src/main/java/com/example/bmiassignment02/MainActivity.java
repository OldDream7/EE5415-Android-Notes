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

/** View：只负责控件、输入文字、观察结果与页面跳转；收费公式放在 Calculator。 */
public class MainActivity extends SupportActivity {
    private EditText minutesEditText;
    private RadioGroup vehicleRadioGroup;
    private RadioButton smallRadioButton, largeRadioButton;
    private ParkingViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 横屏时系统会选择 layout-land 中同名布局。
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        minutesEditText = findViewById(R.id.minutesEditText);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        vehicleRadioGroup = findViewById(R.id.vehicleRadioGroup);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        smallRadioButton = findViewById(R.id.smallRadioButton);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        largeRadioButton = findViewById(R.id.largeRadioButton);
        // 从当前布局取得 ID 对应的控件，两个方向的布局都应包含它。
        Button calculateButton = findViewById(R.id.calculateButton);
        viewModel = new ViewModelProvider(this).get(ParkingViewModel.class);
        restoreInputPreferences(); // 控件绑定好以后，才可以把记忆值填回去。
        viewModel.saveError().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                viewModel.consumeError();
                Toast.makeText(this, R.string.history_error, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.result().observe(this, result -> {
            if (result != null) {
                viewModel.consume(); // 先消费一次性跳转事件，再显示或跳页。
                showCalculation(result);
            }
        });
        calculateButton.setOnClickListener(v -> {
            String text = minutesEditText.getText().toString().trim();
            String type = selectedVehicle();
            viewModel.calculate(text, type); // 点击只调用调度层，不在这里算费用。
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
        Intent intent = new Intent(this, ReportActivity.class); // 类名仍是 ReportActivity，不要求随工程名修改。
        intent.putExtra("MINUTES", result.minutes); // int 要用 getIntExtra 接收。
        intent.putExtra("VEHICLE_TYPE", result.vehicleType); // String 要用 getStringExtra 接收。
        intent.putExtra("FEE", result.fee); // double 要用 getDoubleExtra 接收。
        startActivity(intent);
    }

    private void restoreInputPreferences() {
        SharedPreferences p = getSharedPreferences("parking_inputs", MODE_PRIVATE);
        minutesEditText.setText(p.getString("minutes", "")); // 与下面 putString 配对。
        String type = p.getString("vehicle_type", "");
        if (ParkingCalculator.SMALL.equals(type)) smallRadioButton.setChecked(true);
        else if (ParkingCalculator.LARGE.equals(type)) largeRadioButton.setChecked(true);
    }

    @Override
    protected void onPause() {
        getSharedPreferences("parking_inputs", MODE_PRIVATE).edit()
                .putString("minutes", minutesEditText.getText().toString())
                .putString("vehicle_type", selectedVehicle() == null ? "" : selectedVehicle())
                .apply(); // 页面离开时保存输入；它和数据库的有效结果保存不是一回事。
        super.onPause();
    }
}
