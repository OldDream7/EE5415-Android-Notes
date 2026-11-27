package com.example.bmiassignment02;

import org.junit.Test;
import static org.junit.Assert.*;

/** 用边界值检查业务规则；不是简单重复实现一份公式。 */
public class ParkingCalculatorTest {
    @Test public void freeAndStartedHoursForBothVehicles() {
        int[] minutes = {0,1,29,30,31,89,90,91,149,150,151};
        double[] expectedSmall = {0,0,0,0,5,5,5,10,10,10,15};
        for (int i=0;i<minutes.length;i++) {
            assertEquals(expectedSmall[i], ParkingCalculator.calculateFee(minutes[i],false),0);
            assertEquals(expectedSmall[i]/5*8,ParkingCalculator.calculateFee(minutes[i],true),0);
        }
    }
    @Test public void parseAndRejectBadInput() {
        assertEquals(R.string.error_empty,ParkingCalculator.calculate("", "SMALL").error);
        assertEquals(R.string.error_empty,ParkingCalculator.calculate("   ", "SMALL").error);
        assertEquals(R.string.error_empty,ParkingCalculator.calculate(null, "SMALL").error);
        assertEquals(R.string.error_vehicle,ParkingCalculator.calculate("31",null).error);
        assertEquals(R.string.error_vehicle,ParkingCalculator.calculate("31","小型车").error);
        for (String text : new String[]{"1.5","abc","2147483648","NaN","Infinity"})
            assertEquals(R.string.error_number,ParkingCalculator.calculate(text,"SMALL").error);
        assertEquals(R.string.error_nonnegative,ParkingCalculator.calculate("-1","SMALL").error);
        ParkingCalculator.Calculation result=ParkingCalculator.calculate(" 91 ","LARGE");
        assertEquals(0,result.error);assertEquals(91,result.minutes);
        assertEquals("LARGE",result.vehicleType);assertEquals(16,result.fee,0);
        assertEquals(0,ParkingCalculator.calculate("0","SMALL").error);
    }
    @Test public void intMaximumDoesNotOverflowStartedHours() {
        assertEquals(286331152.0,ParkingCalculator.calculateFee(Integer.MAX_VALUE,true),0);
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNegativeDirectCall() {
        ParkingCalculator.calculateFee(-1,false);
    }
}
