package com.example.bmiassignment02;


public final class ParkingCalculator {
    public static final String SMALL = "SMALL";
    public static final String LARGE = "LARGE";
    private ParkingCalculator() {}


    public static final class Calculation {
        public final int minutes;
        public final String vehicleType;
        public final double fee;
        public final int error;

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

        try {
            minutes = Integer.parseInt(minutesText.trim());
        } catch (NumberFormatException e) {
            return error(R.string.error_number);
        }
        if (minutes < 0) return error(R.string.error_nonnegative);
        return new Calculation(minutes, vehicleType, calculateFee(minutes, LARGE.equals(vehicleType)), 0);
    }

    public static double calculateFee(int minutes, boolean largeVehicle) {
        if (minutes < 0) throw new IllegalArgumentException("Minutes must not be negative");
        if (minutes <= 30) return 0.0;
        int chargeableMinutes = minutes - 30;
        int hours = (int) Math.ceil(chargeableMinutes / 60.0);
        double hourlyRate = largeVehicle ? 8.0 : 5.0;
        return hours * hourlyRate;
    }

    private static Calculation error(int message) {
        return new Calculation(0, null, 0.0, message);
    }
}
