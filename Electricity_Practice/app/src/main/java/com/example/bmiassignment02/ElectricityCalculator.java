package com.example.bmiassignment02;

import java.math.BigDecimal;
import java.math.RoundingMode;


public final class ElectricityCalculator {
    public static final String RESIDENT="RESIDENT", BUSINESS="BUSINESS";
    private ElectricityCalculator() {}
    public static final class Calculation {
        public final double usage,bill;
        public final String tariff;
        public final int error;
        private Calculation(double usage,String tariff,double bill,int error) {
            this.usage=usage;this.tariff=tariff;this.bill=bill;this.error=error;
        }
    }
    public static Calculation calculate(String usageText,String tariff) {
        if (usageText==null||usageText.trim().isEmpty()) return error(R.string.error_empty);
        if (!RESIDENT.equals(tariff)&&!BUSINESS.equals(tariff)) return error(R.string.error_tariff);
        BigDecimal usage;
        try { usage=new BigDecimal(usageText.trim()); }
        catch(NumberFormatException e) {return error(R.string.error_number);}
        if (usage.signum()<0||usage.compareTo(new BigDecimal("100000"))>0) return error(R.string.error_range);
        if (usage.scale()>2) return error(R.string.error_precision);
        BigDecimal bill;
        if (BUSINESS.equals(tariff)) {
            bill=usage.multiply(new BigDecimal("1.20"));
        } else {
            BigDecimal band=new BigDecimal("200");
            BigDecimal first=usage.min(band);
            BigDecimal second=usage.subtract(band).max(BigDecimal.ZERO).min(band);
            BigDecimal third=usage.subtract(new BigDecimal("400")).max(BigDecimal.ZERO);
            bill=first.multiply(new BigDecimal("0.50")).add(second.multiply(new BigDecimal("0.80")))
                    .add(third.multiply(new BigDecimal("1.00")));
        }

        bill=bill.setScale(2,RoundingMode.HALF_UP);
        return new Calculation(usage.doubleValue(),tariff,bill.doubleValue(),0);
    }
    private static Calculation error(int resource) {return new Calculation(0,null,0,resource);}
}
