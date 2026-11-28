package com.example.bmiassignment02;

import java.math.BigDecimal;
import java.math.RoundingMode;


public final class GradeCalculator {
    private GradeCalculator() {}
    public static final class Calculation {
        public final double assignmentScore, midtermScore, finalScore, total;
        public final int error;
        private Calculation(double assignment, double midterm, double exam, double total, int error) {
            assignmentScore=assignment;midtermScore=midterm;finalScore=exam;
            this.total=total;this.error=error;
        }
    }
    public static Calculation calculate(String assignment, String midterm, String exam) {
        if (empty(assignment)||empty(midterm)||empty(exam)) return error(R.string.error_empty);
        BigDecimal a,m,f;
        try {

            a=new BigDecimal(assignment.trim());m=new BigDecimal(midterm.trim());f=new BigDecimal(exam.trim());
        } catch (NumberFormatException e) { return error(R.string.error_number); }
        if (!valid(a)||!valid(m)||!valid(f)) return error(R.string.error_range);

        if (a.scale()>2||m.scale()>2||f.scale()>2) return error(R.string.error_precision);
        BigDecimal total=a.multiply(new BigDecimal("0.20"))
                .add(m.multiply(new BigDecimal("0.30"))).add(f.multiply(new BigDecimal("0.50")))
                .setScale(2,RoundingMode.HALF_UP);
        return new Calculation(a.doubleValue(),m.doubleValue(),f.doubleValue(),total.doubleValue(),0);
    }
    public static String grade(double total) {
        if (total>=80) return "A";
        if (total>=70) return "B";
        if (total>=60) return "C";
        if (total>=50) return "D";
        return "F";
    }
    private static boolean empty(String text) {return text==null||text.trim().isEmpty();}
    private static boolean valid(BigDecimal score) {return score.signum()>=0&&score.compareTo(new BigDecimal("100"))<=0;}
    private static Calculation error(int resource) {return new Calculation(0,0,0,0,resource);}
}
