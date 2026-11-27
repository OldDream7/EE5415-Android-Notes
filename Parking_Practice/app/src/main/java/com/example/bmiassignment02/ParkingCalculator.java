package com.example.bmiassignment02;

/** 业务规则层：输入字符串进来，计算结果或错误出去；不操作页面，也不写数据库。 */
public final class ParkingCalculator {
    public static final String SMALL = "SMALL"; // 稳定代号：不随中英文界面变化。
    public static final String LARGE = "LARGE";
    private ParkingCalculator() {} // 工具类只用静态方法，不需要创建对象。

    /** 对应 AS5 的 Calculation：字段换了，所有读取它的地方都必须同步。 */
    public static final class Calculation {
        public final int minutes; // 总停车时长，单位是分钟。
        public final String vehicleType; // 车型代号，不保存界面上翻译后的文字。
        public final double fee; // 最终费用；使用 double 方便与原 AS5 对照。
        public final int error; // 0 表示成功；其他值是 R.string 中错误文字的资源 ID。

        private Calculation(int minutes, String vehicleType, double fee, int error) {
            this.minutes = minutes;
            this.vehicleType = vehicleType;
            this.fee = fee;
            this.error = error;
        }
    }

    public static Calculation calculate(String minutesText, String vehicleType) {
        if (minutesText == null || minutesText.trim().isEmpty()) return error(R.string.error_empty);
        if (!SMALL.equals(vehicleType) && !LARGE.equals(vehicleType)) return error(R.string.error_vehicle);
        int minutes;
        // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
        try {
            minutes = Integer.parseInt(minutesText.trim()); // 小数、字母、超出 int 范围都会进入 catch。
        } catch (NumberFormatException e) {
            return error(R.string.error_number);
        }
        if (minutes < 0) return error(R.string.error_nonnegative); // 新题允许 0，不能照搬 BMI 的正数检查。
        return new Calculation(minutes, vehicleType, calculateFee(minutes, LARGE.equals(vehicleType)), 0);
    }

    public static double calculateFee(int minutes, boolean largeVehicle) {
        if (minutes < 0) throw new IllegalArgumentException("Minutes must not be negative");
        if (minutes <= 30) return 0.0; // 免费边界：恰好 30 分钟仍然免费。
        int chargeableMinutes = minutes - 30; // 先扣掉免费部分，再计算收费小时。
        int hours = (int) Math.ceil(chargeableMinutes / 60.0); // 31 分钟收 1 小时；91 分钟收 2 小时。
        double hourlyRate = largeVehicle ? 8.0 : 5.0; // 练习假设，不是实际停车场规定。
        return hours * hourlyRate;
    }

    private static Calculation error(int message) {
        return new Calculation(0, null, 0.0, message); // 错误对象不应写入数据库。
    }
}
