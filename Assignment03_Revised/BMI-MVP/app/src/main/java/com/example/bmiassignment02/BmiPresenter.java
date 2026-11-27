package com.example.bmiassignment02;

public final class BmiPresenter {
    private BmiContract.View view;

    public BmiPresenter(BmiContract.View view) {
        this.view = view;
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {
        BmiCalculator.Calculation result =
                BmiCalculator.calculate(heightStr, weightStr, ageStr, gender);
        if (view != null) view.showCalculation(result);
    }

    public void detach() {
        view = null;
    }
}
