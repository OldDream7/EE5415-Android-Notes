package com.example.bmiassignment02;

import androidx.lifecycle.*;

public class BmiViewModel extends AndroidViewModel {
    private final BmiHistoryRepository repository;
    private final android.os.Handler main =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();
    private boolean saving;

    public BmiViewModel(android.app.Application app) {
        super(app);
        repository = BmiHistoryRepository.get(app);
    }

    public LiveData<Boolean> saveError() {
        return saveError;
    }

    public void consumeError() {
        saveError.setValue(false);
    }

    private final MutableLiveData<BmiCalculator.Calculation> result = new MutableLiveData<>();

    public LiveData<BmiCalculator.Calculation> result() {
        return result;
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {
        if (saving) return;
        BmiCalculator.Calculation calculated =
                BmiCalculator.calculate(heightStr, weightStr, ageStr, gender);
        if (calculated.error != 0) {
            result.setValue(calculated);
            return;
        }
        saving = true;
        String day = BmiHistoryRepository.today();

        BmiHistoryRepository.IO.execute(
                () -> {
                    try {
                        repository.save(day, calculated);
                        main.post(
                                () -> {
                                    saving = false;
                                    result.setValue(calculated);
                                });
                    } catch (android.database.SQLException e) {
                        main.post(
                                () -> {
                                    saving = false;
                                    saveError.setValue(true);
                                });
                    }
                });
    }

    public void consume() {
        result.setValue(null);
    }
}
