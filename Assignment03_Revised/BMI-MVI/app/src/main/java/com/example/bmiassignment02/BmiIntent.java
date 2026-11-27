package com.example.bmiassignment02;

public final class BmiIntent {
    public final boolean submit;
    public final String heightStr, weightStr, ageStr, gender;

    private BmiIntent(boolean submit, String h, String w, String a, String g) {
        this.submit = submit;
        heightStr = h;
        weightStr = w;
        ageStr = a;
        gender = g;
    }

    public static BmiIntent submit(String h, String w, String a, String g) {
        return new BmiIntent(true, h, w, a, g);
    }

    public static BmiIntent consume() {
        return new BmiIntent(false, null, null, null, null);
    }
}
