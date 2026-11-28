package com.example.bmiassignment02;

import android.app.Application;
import android.database.SQLException;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


public class GradeViewModel extends AndroidViewModel {
    private final GradeHistoryRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<GradeCalculator.Calculation> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();
    private boolean saving;

    public GradeViewModel(Application app) {
        super(app);
        repository = GradeHistoryRepository.get(app);
    }
    public LiveData<GradeCalculator.Calculation> result() { return result; }
    public LiveData<Boolean> saveError() { return saveError; }
    public void consume() { result.setValue(null); }
    public void consumeError() { saveError.setValue(false); }

    public void calculate(String assignmentScoreText, String midtermScoreText, String finalScoreText) {
        if (saving) return;
        GradeCalculator.Calculation calculated = GradeCalculator.calculate(assignmentScoreText, midtermScoreText, finalScoreText);
        if (calculated.error != 0) {
            result.setValue(calculated);
            return;
        }
        saving = true;
        String day = GradeHistoryRepository.today();
        GradeHistoryRepository.IO.execute(() -> {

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
