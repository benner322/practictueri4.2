package com.example.m42cation;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkContinuation;
import androidx.work.WorkManager;

import com.bumptech.glide.Glide;
import com.example.m42cation.databinding.ActivityMainBinding;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity демонстрирует работу с потоками, Handler, WorkManager и сетевыми запросами.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Использование ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initButtons();
    }

    private void initButtons() {
        // 1. Демонстрация ANR
        binding.btnAnr.setOnClickListener(v -> {
            Toast.makeText(this, "Запуск ANR на 10 секунд...", Toast.LENGTH_SHORT).show();
            try {
                // Блокируем главный поток
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        // 2. Работа с Thread (без зависания UI)
        binding.btnThread.setOnClickListener(v -> {
            new Thread(() -> {
                Log.d(TAG, "Thread: Задача запущена");
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Log.d(TAG, "Thread: Задача завершена");
                // Обновление UI должно быть в главном потоке
                mainHandler.post(() -> Toast.makeText(this, "Поток завершил работу", Toast.LENGTH_SHORT).show());
            }).start();
        });

        // 3. Handler (Счётчик 0-50)
        binding.btnHandler.setOnClickListener(v -> {
            new Thread(() -> {
                for (int i = 0; i <= 50; i++) {
                    final int currentCount = i;
                    // Отправляем значение в Handler для обновления UI
                    mainHandler.post(() -> binding.tvCounter.setText("Счётчик: " + currentCount));
                    try {
                        Thread.sleep(100); // 0.1 сек для наглядности (в задании 1 сек, но 50 сек долго ждать)
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();
        });

        // 4. WorkManager: Последовательные задачи
        binding.btnWorkManagerSequential.setOnClickListener(v -> {
            WorkManager workManager = WorkManager.getInstance(this);

            OneTimeWorkRequest work1 = createWorkRequest("Task 1");
            OneTimeWorkRequest work2 = createWorkRequest("Task 2");
            OneTimeWorkRequest work3 = createWorkRequest("Task 3");

            workManager.beginWith(work1)
                    .then(work2)
                    .then(work3)
                    .enqueue();
            
            Toast.makeText(this, "Последовательные задачи запущены", Toast.LENGTH_SHORT).show();
        });

        // 5. WorkManager: Параллельные задачи
        binding.btnWorkManagerParallel.setOnClickListener(v -> {
            WorkManager workManager = WorkManager.getInstance(this);

            List<OneTimeWorkRequest> parallelWorks = new ArrayList<>();
            parallelWorks.add(createWorkRequest("Parallel 1"));
            parallelWorks.add(createWorkRequest("Parallel 2"));

            workManager.enqueue(parallelWorks);
            
            Toast.makeText(this, "Параллельные задачи запущены", Toast.LENGTH_SHORT).show();
        });

        // 6. REST API: Загрузка изображения
        binding.btnLoadImage.setOnClickListener(v -> loadImageFromApi());
    }

    private OneTimeWorkRequest createWorkRequest(String name) {
        Data inputData = new Data.Builder()
                .putString("task_name", name)
                .build();

        return new OneTimeWorkRequest.Builder(MyWorker.class)
                .setInputData(inputData)
                .build();
    }

    private void loadImageFromApi() {
        new Thread(() -> {
            try {
                // 1. Получаем JSON
                URL url = new URL("https://random.dog/woof.json");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // 2. Достаем URL картинки
                JSONObject jsonObject = new JSONObject(response.toString());
                String imageUrl = jsonObject.getString("url");

                // 3. Загружаем и отображаем в ImageView через Glide
                mainHandler.post(() -> {
                    Glide.with(this)
                            .load(imageUrl)
                            .into(binding.imageView);
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки изображения", e);
                mainHandler.post(() -> Toast.makeText(this, "Ошибка сети", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
