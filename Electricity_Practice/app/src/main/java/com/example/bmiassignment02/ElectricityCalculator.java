package com.example.bmiassignment02;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 阶梯电费业务层：分段累计，不能用最后一档单价乘全部用电量。规则仅用于练习。 */
public final class ElectricityCalculator {
    public static final String RESIDENT="RESIDENT", BUSINESS="BUSINESS"; // 稳定代号，不依赖翻译。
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
        if (usage.scale()>2) return error(R.string.error_precision); // 练习输入最多两位小数。
        BigDecimal bill;
        if (BUSINESS.equals(tariff)) {
            bill=usage.multiply(new BigDecimal("1.20")); // 商业类型全部按单一单价。
        } else {
            BigDecimal band=new BigDecimal("200");
            BigDecimal first=usage.min(band); // 第一档最多 200。
            BigDecimal second=usage.subtract(band).max(BigDecimal.ZERO).min(band); // 第二档取超出 200、最多再 200。
            BigDecimal third=usage.subtract(new BigDecimal("400")).max(BigDecimal.ZERO); // 第三档只取超出 400 的部分。
            bill=first.multiply(new BigDecimal("0.50")).add(second.multiply(new BigDecimal("0.80")))
                    .add(third.multiply(new BigDecimal("1.00")));
        }
        // 只在最终金额四舍五入，不能先把各档或用电量随意取整。
        bill=bill.setScale(2,RoundingMode.HALF_UP);
        return new Calculation(usage.doubleValue(),tariff,bill.doubleValue(),0);
    }
    private static Calculation error(int resource) {return new Calculation(0,null,0,resource);}
}
