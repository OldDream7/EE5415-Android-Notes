package com.example.bmiassignment02;

import android.content.*;
import android.os.Bundle;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;


public class MainActivity extends SupportActivity {
    private GradeViewModel viewModel;
    private EditText assignmentEditText;
    private EditText midtermEditText;
    private EditText finalEditText;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.app_name);
        assignmentEditText=findViewById(R.id.assignmentEditText);
        midtermEditText=findViewById(R.id.midtermEditText);
        finalEditText=findViewById(R.id.finalEditText);
        viewModel=new ViewModelProvider(this).get(GradeViewModel.class);
        restoreInputPreferences();
        viewModel.saveError().observe(this,failed->{
            if(Boolean.TRUE.equals(failed)) {viewModel.consumeError();Toast.makeText(this,R.string.history_error,Toast.LENGTH_LONG).show();}
        });
        viewModel.result().observe(this,result->{
            if(result!=null) {viewModel.consume();showCalculation(result);}
        });
        findViewById(R.id.calculateButton).setOnClickListener(v->{
            String assignmentScoreText=assignmentEditText.getText().toString().trim();
            String midtermScoreText=midtermEditText.getText().toString().trim();
            String finalScoreText=finalEditText.getText().toString().trim();
            viewModel.calculate(assignmentScoreText, midtermScoreText, finalScoreText);
        });
    }
    private void showCalculation(GradeCalculator.Calculation result) {
        if(result.error!=0) {Toast.makeText(this,result.error,Toast.LENGTH_SHORT).show();return;}
        Intent intent=new Intent(this,ReportActivity.class);
        intent.putExtra("ASSIGNMENT",result.assignmentScore);
        intent.putExtra("MIDTERM",result.midtermScore);
        intent.putExtra("FINAL",result.finalScore);
        intent.putExtra("TOTAL",result.total);
        startActivity(intent);
    }
    private void restoreInputPreferences() {
        SharedPreferences p=getSharedPreferences("grade_inputs",MODE_PRIVATE);
        assignmentEditText.setText(p.getString("assignment",""));
        midtermEditText.setText(p.getString("midterm",""));
        finalEditText.setText(p.getString("final_exam",""));
    }
    @Override protected void onPause() {

        getSharedPreferences("grade_inputs",MODE_PRIVATE).edit()
                .putString("assignment",assignmentEditText.getText().toString())
                .putString("midterm",midtermEditText.getText().toString())
                .putString("final_exam",finalEditText.getText().toString())
                .apply();
        super.onPause();
    }
}
