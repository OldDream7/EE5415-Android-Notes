package com.example.bmiassignment02;

import android.app.Application;
import android.database.SQLException;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/** 调度层：接收页面输入，调用规则层，后台保存，再通知页面显示结果。 */
public class ParkingViewModel extends AndroidViewModel {
    private final ParkingHistoryRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper()); // 将后台结果送回 UI 主线程。
    private final MutableLiveData<ParkingCalculator.Calculation> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();
    private boolean saving; // 防止快速重复点击造成多次保存和跳页。

    public ParkingViewModel(Application app) {
        super(app);
        repository = ParkingHistoryRepository.get(app); // 使用 Application Context，避免持有 Activity。
    }
    public LiveData<ParkingCalculator.Calculation> result() { return result; }
    public LiveData<Boolean> saveError() { return saveError; }
    public void consume() { result.setValue(null); } // 页面已处理本次结果后清除，避免旋转时重复跳转。
    public void consumeError() { saveError.setValue(false); }

    public void calculate(String minutesText, String vehicleType) {
        if (saving) return;
        ParkingCalculator.Calculation calculated = ParkingCalculator.calculate(minutesText, vehicleType);
        if (calculated.error != 0) {
            result.setValue(calculated); // 校验失败也通知页面，由页面显示 Toast。
            return; // 非法输入到此结束，不写数据库。
        }
        saving = true;
        String day = ParkingHistoryRepository.today(); // 每次点击成功计算时确定记录所属日期。
        ParkingHistoryRepository.IO.execute(() -> {
            // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
            try {
                repository.save(day, calculated); // 磁盘操作放在后台线程。
                main.post(() -> {
                    saving = false;
                    result.setValue(calculated); // 保存成功后才允许页面进入报告。
                });
            } catch (SQLException e) {
                main.post(() -> {
                    saving = false;
                    saveError.setValue(true); // 保存失败单独提示，不伪装成成功。
                });
            }
        });
    }
}
