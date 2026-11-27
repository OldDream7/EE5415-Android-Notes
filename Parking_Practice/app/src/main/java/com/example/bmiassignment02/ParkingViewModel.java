package com.example.bmiassignment02;

import android.app.Application;
import android.database.SQLException;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


public class ParkingViewModel extends AndroidViewModel {
    private final ParkingHistoryRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<ParkingCalculator.Calculation> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();
    private boolean saving;

    public ParkingViewModel(Application app) {
        super(app);
        repository = ParkingHistoryRepository.get(app);
    }
    public LiveData<ParkingCalculator.Calculation> result() { return result; }
    public LiveData<Boolean> saveError() { return saveError; }
    public void consume() { result.setValue(null); }
    public void consumeError() { saveError.setValue(false); }

    public void calculate(String minutesText, String vehicleType) {
        if (saving) return;
        ParkingCalculator.Calculation calculated = ParkingCalculator.calculate(minutesText, vehicleType);
        if (calculated.error != 0) {
            result.setValue(calculated);
            return;
        }
        saving = true;
        String day = ParkingHistoryRepository.today();
        ParkingHistoryRepository.IO.execute(() -> {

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
