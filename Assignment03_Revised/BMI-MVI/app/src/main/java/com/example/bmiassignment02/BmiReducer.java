package com.example.bmiassignment02;

public final class BmiReducer {
    public static BmiState reduce(BmiState old, BmiIntent intent) {
        if (intent.submit)
            return new BmiState(
                    BmiCalculator.calculate(
                            intent.heightStr, intent.weightStr, intent.ageStr, intent.gender));
        return new BmiState(null);
    }
}
