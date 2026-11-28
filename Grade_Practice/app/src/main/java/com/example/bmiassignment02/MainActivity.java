package com.example.bmiassignment02;

import android.content.*;
import android.os.Bundle;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;

/** 输入页：读控件、恢复输入、观察结果；公式不写在按钮事件里。 */
public class MainActivity extends SupportActivity {
    private GradeViewModel viewModel;
    private EditText assignmentEditText; // 作业成绩输入控件。
    private EditText midtermEditText; // 期中成绩输入控件。
    private EditText finalEditText; // 期末成绩输入控件。
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 横屏自动匹配 layout-land 中同名布局。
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
            if(result!=null) {viewModel.consume();showCalculation(result);} // 消费一次性事件，避免重建后重复跳转。
        });
        findViewById(R.id.calculateButton).setOnClickListener(v->{
            String assignmentScoreText=assignmentEditText.getText().toString().trim();
            String midtermScoreText=midtermEditText.getText().toString().trim();
            String finalScoreText=finalEditText.getText().toString().trim();
            viewModel.calculate(assignmentScoreText, midtermScoreText, finalScoreText); // 把文本交给业务层校验。
        });
    }
    private void showCalculation(GradeCalculator.Calculation result) {
        if(result.error!=0) {Toast.makeText(this,result.error,Toast.LENGTH_SHORT).show();return;}
        Intent intent=new Intent(this,ReportActivity.class);
        intent.putExtra("ASSIGNMENT",result.assignmentScore); // double：报告用 getDoubleExtra 接收。
        intent.putExtra("MIDTERM",result.midtermScore); // double：报告用 getDoubleExtra 接收。
        intent.putExtra("FINAL",result.finalScore); // double：报告用 getDoubleExtra 接收。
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
        // 离开时记住输入文字；数据库另行只保存成功计算后的结果。
        getSharedPreferences("grade_inputs",MODE_PRIVATE).edit()
                .putString("assignment",assignmentEditText.getText().toString())
                .putString("midterm",midtermEditText.getText().toString())
                .putString("final_exam",finalEditText.getText().toString())
                .apply();
        super.onPause();
    }
}
