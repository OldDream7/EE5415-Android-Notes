package com.example.bmiassignment02;

import android.app.Application;
import android.database.SQLException;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


public class ElectricityViewModel extends AndroidViewModel {
    private final ElectricityHistoryRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<ElectricityCalculator.Calculation> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();
    private boolean saving;

    public ElectricityViewModel(Application app) {
        super(app);
        repository = ElectricityHistoryRepository.get(app);
    }
    public LiveData<ElectricityCalculator.Calculation> result() { return result; }
    public LiveData<Boolean> saveError() { return saveError; }
    public void consume() { result.setValue(null); }
    public void consumeError() { saveError.setValue(false); }

    public void calculate(String usageText, String tariff) {
        if (saving) return;
        ElectricityCalculator.Calculation calculated = ElectricityCalculator.calculate(usageText, tariff);
        if (calculated.error != 0) {
            result.setValue(calculated);
            return;
        }
        saving = true;
        String day = ElectricityHistoryRepository.today();
        ElectricityHistoryRepository.IO.execute(() -> {

            try {
                repository.save(day, calculated);
                main.post(() -> {
                    saving = false;
                    result.setValue(calculated);
                });
            } catch (SQLException e) {
                main.post(() -> {
                    saving = false;
                    saveError.setValue(true);
                });
            }
        });
    }
}
