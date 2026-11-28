package com.example.bmiassignment02;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 成绩业务层：只校验和计算，不操作控件、不访问数据库。所有分数与权重都是练习假设。 */
public final class GradeCalculator {
    private GradeCalculator() {}
    public static final class Calculation {
        public final double assignmentScore, midtermScore, finalScore, total;
        public final int error; // 0 成功，非零为错误字符串资源 ID；沿用 AS5 约定。
        private Calculation(double assignment, double midterm, double exam, double total, int error) {
            assignmentScore=assignment;midtermScore=midterm;finalScore=exam;
            this.total=total;this.error=error;
        }
    }
    public static Calculation calculate(String assignment, String midterm, String exam) {
        if (empty(assignment)||empty(midterm)||empty(exam)) return error(R.string.error_empty);
        BigDecimal a,m,f;
        try {
            // 由文本创建十进制数，避免用 new BigDecimal(double) 带入二进制浮点误差。
            a=new BigDecimal(assignment.trim());m=new BigDecimal(midterm.trim());f=new BigDecimal(exam.trim());
        } catch (NumberFormatException e) { return error(R.string.error_number); }
        if (!valid(a)||!valid(m)||!valid(f)) return error(R.string.error_range);
        // 每项最多两位小数；先限制精度，也防止极端科学计数输入占用大量资源。
        if (a.scale()>2||m.scale()>2||f.scale()>2) return error(R.string.error_precision);
        BigDecimal total=a.multiply(new BigDecimal("0.20"))
                .add(m.multiply(new BigDecimal("0.30"))).add(f.multiply(new BigDecimal("0.50")))
                .setScale(2,RoundingMode.HALF_UP); // 先按规则四舍五入，再按显示的总评评等级。
        return new Calculation(a.doubleValue(),m.doubleValue(),f.doubleValue(),total.doubleValue(),0);
    }
    public static String grade(double total) {
        if (total>=80) return "A"; // 从高分往低分判断，边界恰好相等也计入该等级。
        if (total>=70) return "B";
        if (total>=60) return "C";
        if (total>=50) return "D";
        return "F";
    }
    private static boolean empty(String text) {return text==null||text.trim().isEmpty();}
    private static boolean valid(BigDecimal score) {return score.signum()>=0&&score.compareTo(new BigDecimal("100"))<=0;}
    private static Calculation error(int resource) {return new Calculation(0,0,0,0,resource);}
}
