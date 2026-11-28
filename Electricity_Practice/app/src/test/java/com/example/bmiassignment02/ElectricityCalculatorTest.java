package com.example.bmiassignment02;
import org.junit.Test;
import static org.junit.Assert.*;

/** 阶梯前后、不同类型和小额舍入都有独立预期值。 */
public class ElectricityCalculatorTest {
    @Test public void progressiveTierBoundaries() {
        String[] usage={"0","199.99","200","200.01","399.99","400","400.01","450","100000"};
        double[] expected={0,100,100,100.01,259.99,260,260.01,310,99860};
        for(int i=0;i<usage.length;i++){
            ElectricityCalculator.Calculation r=ElectricityCalculator.calculate(usage[i],"RESIDENT");
            assertEquals(0,r.error);assertEquals(expected[i],r.bill,0);
        }
    }
    @Test public void businessUsesSingleRate() {
        assertEquals(540,ElectricityCalculator.calculate("450","BUSINESS").bill,0);
        assertEquals(120000,ElectricityCalculator.calculate("100000","BUSINESS").bill,0);
    }
    @Test public void decimalRoundingIsHalfUp() {
        assertEquals(.01,ElectricityCalculator.calculate("0.01","RESIDENT").bill,0);
        assertEquals(.02,ElectricityCalculator.calculate("0.03","RESIDENT").bill,0);
        assertEquals(.01,ElectricityCalculator.calculate("0.01","BUSINESS").bill,0);
        assertEquals(100.01,ElectricityCalculator.calculate("200.01","RESIDENT").bill,0);
    }
    @Test public void invalidTypeRangeFormatAndPrecision() {
        assertEquals(R.string.error_empty,ElectricityCalculator.calculate(" ","RESIDENT").error);
        assertEquals(R.string.error_tariff,ElectricityCalculator.calculate("1",null).error);
        assertEquals(R.string.error_tariff,ElectricityCalculator.calculate("1","居民").error);
        for(String value:new String[]{"NaN","Infinity","abc"})assertEquals(R.string.error_number,ElectricityCalculator.calculate(value,"RESIDENT").error);
        for(String value:new String[]{"-0.01","100000.01","1e100"})assertEquals(R.string.error_range,ElectricityCalculator.calculate(value,"RESIDENT").error);
        assertEquals(R.string.error_precision,ElectricityCalculator.calculate("1.001","RESIDENT").error);
        assertEquals(0,ElectricityCalculator.calculate(" 200.00 ","RESIDENT").error);
    }
}
