package com.example.bmiassignment02;

import android.content.*;
import android.os.Bundle;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;

/** 输入页：读控件、恢复输入、观察结果；公式不写在按钮事件里。 */
public class MainActivity extends SupportActivity {
    private ElectricityViewModel viewModel;
    private EditText usageEditText; // 用电量输入控件。
    private RadioButton residentRadioButton,businessRadioButton;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 横屏自动匹配 layout-land 中同名布局。
        setTitle(R.string.app_name);
        usageEditText=findViewById(R.id.usageEditText);
        residentRadioButton=findViewById(R.id.residentRadioButton);
        businessRadioButton=findViewById(R.id.businessRadioButton);
        viewModel=new ViewModelProvider(this).get(ElectricityViewModel.class);
        restoreInputPreferences();
        viewModel.saveError().observe(this,failed->{
            if(Boolean.TRUE.equals(failed)) {viewModel.consumeError();Toast.makeText(this,R.string.history_error,Toast.LENGTH_LONG).show();}
        });
        viewModel.result().observe(this,result->{
            if(result!=null) {viewModel.consume();showCalculation(result);} // 消费一次性事件，避免重建后重复跳转。
        });
        findViewById(R.id.calculateButton).setOnClickListener(v->{
            String usageText=usageEditText.getText().toString().trim();
            String tariff=selectedTariff();
            viewModel.calculate(usageText, tariff); // 把文本交给业务层校验。
        });
    }
    private String selectedTariff() {
        return residentRadioButton.isChecked()?ElectricityCalculator.RESIDENT:
                businessRadioButton.isChecked()?ElectricityCalculator.BUSINESS:null;
    }
    private void showCalculation(ElectricityCalculator.Calculation result) {
        if(result.error!=0) {Toast.makeText(this,result.error,Toast.LENGTH_SHORT).show();return;}
        Intent intent=new Intent(this,ReportActivity.class);
        intent.putExtra("USAGE",result.usage); // double：报告用 getDoubleExtra 接收。
        intent.putExtra("TARIFF",result.tariff); // String：报告用 getStringExtra 接收。
        intent.putExtra("BILL",result.bill);
        startActivity(intent);
    }
    private void restoreInputPreferences() {
        SharedPreferences p=getSharedPreferences("electricity_inputs",MODE_PRIVATE);
        usageEditText.setText(p.getString("usage",""));
        String tariff=p.getString("tariff","");
        if(ElectricityCalculator.RESIDENT.equals(tariff))residentRadioButton.setChecked(true);
        else if(ElectricityCalculator.BUSINESS.equals(tariff))businessRadioButton.setChecked(true);
    }
    @Override protected void onPause() {
        // 离开时记住输入文字；数据库另行只保存成功计算后的结果。
        getSharedPreferences("electricity_inputs",MODE_PRIVATE).edit()
                .putString("usage",usageEditText.getText().toString())
                .putString("tariff",selectedTariff()==null?"":selectedTariff())
                .apply();
        super.onPause();
    }
}
