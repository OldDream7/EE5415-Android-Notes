package com.example.bmiassignment02;
import org.junit.Test;
import static org.junit.Assert.*;

/** 使用手算值和分界检查，避免只是把公式抄进测试。 */
public class GradeCalculatorTest {
    @Test public void weightedExampleAndExtremes() {
        GradeCalculator.Calculation r=GradeCalculator.calculate("80","70","90");
        assertEquals(0,r.error);assertEquals(82,r.total,0);assertEquals("A",GradeCalculator.grade(r.total));
        assertEquals(0,GradeCalculator.calculate("0","0","0").total,0);
        assertEquals(100,GradeCalculator.calculate("100","100","100").total,0);
        assertEquals(20,GradeCalculator.calculate("100","0","0").total,0);
        assertEquals(30,GradeCalculator.calculate("0","100","0").total,0);
        assertEquals(50,GradeCalculator.calculate("0","0","100").total,0);
    }
    @Test public void allGradeBoundaries() {
        double[] totals={0,49.99,50,59.99,60,69.99,70,79.99,80,100};
        String[] grades={"F","F","D","D","C","C","B","B","A","A"};
        for(int i=0;i<totals.length;i++)assertEquals(grades[i],GradeCalculator.grade(totals[i]));
    }
    @Test public void roundsHalfUpBeforeClassification() {
        GradeCalculator.Calculation r=GradeCalculator.calculate("0","0","99.99");
        assertEquals(50,r.total,0);assertEquals("D",GradeCalculator.grade(r.total));
        assertEquals(49.99,GradeCalculator.calculate("0","0","99.98").total,0);
    }
    @Test public void invalidAndPrecisionInputs() {
        assertEquals(R.string.error_empty,GradeCalculator.calculate(null,"1","1").error);
        assertEquals(R.string.error_empty,GradeCalculator.calculate("1"," ","1").error);
        for(String input:new String[]{"NaN","Infinity","abc"})assertEquals(R.string.error_number,GradeCalculator.calculate(input,"1","1").error);
        for(String input:new String[]{"-0.01","100.01","1e100"})assertEquals(R.string.error_range,GradeCalculator.calculate("1",input,"1").error);
        assertEquals(R.string.error_precision,GradeCalculator.calculate("1","1","0.001").error);
        assertEquals(0,GradeCalculator.calculate(" 80 ","70.00","90").error);
    }
}
