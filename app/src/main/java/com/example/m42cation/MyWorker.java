package com.example.m42cation;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * Класс-воркер для демонстрации фоновых задач через WorkManager.
 */
public class MyWorker extends Worker {

    private static final String TAG = "MyWorker";

    public MyWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Получаем имя задачи из входных данных для логов
        String taskName = getInputData().getString("task_name");
        if (taskName == null) taskName = "Unknown Task";

        Log.d(TAG, "Воркер начал работу: " + taskName);

        try {
            // Имитация долгой работы (3 секунды)
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Log.e(TAG, "Воркер прерван: " + taskName);
            return Result.failure();
        }

        Log.d(TAG, "Воркер успешно завершил работу: " + taskName);
        return Result.success();
    }
}
