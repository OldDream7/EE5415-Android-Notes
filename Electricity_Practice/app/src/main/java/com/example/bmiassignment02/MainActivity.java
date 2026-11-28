package com.example.bmiassignment02;

import android.content.*;
import android.os.Bundle;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;


public class MainActivity extends SupportActivity {
    private ElectricityViewModel viewModel;
    private EditText usageEditText;
    private RadioButton residentRadioButton,businessRadioButton;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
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
            if(result!=null) {viewModel.consume();showCalculation(result);}
        });
        findViewById(R.id.calculateButton).setOnClickListener(v->{
            String usageText=usageEditText.getText().toString().trim();
            String tariff=selectedTariff();
            viewModel.calculate(usageText, tariff);
        });
    }
    private String selectedTariff() {
        return residentRadioButton.isChecked()?ElectricityCalculator.RESIDENT:
                businessRadioButton.isChecked()?ElectricityCalculator.BUSINESS:null;
    }
    private void showCalculation(ElectricityCalculator.Calculation result) {
        if(result.error!=0) {Toast.makeText(this,result.error,Toast.LENGTH_SHORT).show();return;}
        Intent intent=new Intent(this,ReportActivity.class);
        intent.putExtra("USAGE",result.usage);
        intent.putExtra("TARIFF",result.tariff);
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

        getSharedPreferences("electricity_inputs",MODE_PRIVATE).edit()
                .putString("usage",usageEditText.getText().toString())
                .putString("tariff",selectedTariff()==null?"":selectedTariff())
                .apply();
        super.onPause();
    }
}
