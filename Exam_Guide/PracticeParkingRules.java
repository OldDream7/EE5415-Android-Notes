package com.example.bmiassignment02;

public final class PracticeParkingRules {
    private PracticeParkingRules() {}

    public static double calculateFee(int minutes, boolean largeVehicle) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Minutes must not be negative");
        }
        if (minutes <= 30) return 0.0;
        int chargeableMinutes = minutes - 30;
        int hours = (int) Math.ceil(chargeableMinutes / 60.0);
        double hourlyRate = largeVehicle ? 8.0 : 5.0;
        return hours * hourlyRate;
    }
}
