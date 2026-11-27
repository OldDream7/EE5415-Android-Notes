package com.example.bmiassignment02;

import androidx.lifecycle.*;

public class BmiViewModel extends ViewModel {
    private final MutableLiveData<BmiCalculator.Calculation> result = new MutableLiveData<>();

    public LiveData<BmiCalculator.Calculation> result() {
        return result;
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {
        result.setValue(BmiCalculator.calculate(heightStr, weightStr, ageStr, gender));
    }

    public void consume() {
        result.setValue(null);
    }
}
