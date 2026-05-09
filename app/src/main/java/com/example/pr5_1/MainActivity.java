package com.example.pr5_1;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class MainActivity extends AppCompatActivity {

    private EditText etFileName, etFileContent;
    private TextView tvFileContent;
    private static final String SAVED_TEXT = "saved_text";
    private static final String SAVED_FILENAME = "saved_filename";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etFileName = findViewById(R.id.etFileName);
        etFileContent = findViewById(R.id.etFileContent);
        tvFileContent = findViewById(R.id.tvFileContent);

        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnAppend = findViewById(R.id.btnAppend);
        Button btnRead = findViewById(R.id.btnRead);
        Button btnDelete = findViewById(R.id.btnDelete);

        //Восстанавление после поворота экрана
        if (savedInstanceState != null) {
            String savedText = savedInstanceState.getString(SAVED_TEXT);
            String savedFileName = savedInstanceState.getString(SAVED_FILENAME);
            if (savedText != null) etFileContent.setText(savedText);
            if (savedFileName != null) etFileName.setText(savedFileName);
        }

        btnCreate.setOnClickListener(v -> createOrWriteFile(false));
        btnAppend.setOnClickListener(v -> createOrWriteFile(true));
        btnRead.setOnClickListener(v -> readFile());
        btnDelete.setOnClickListener(v -> confirmDeleteFile());
    }

    private void createOrWriteFile(boolean append) {
        String fileName = etFileName.getText().toString().trim();
        String content = etFileContent.getText().toString().trim();

        if (TextUtils.isEmpty(fileName)) {
            Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }

        try (FileOutputStream fos = openFileOutput(fileName, append ? MODE_APPEND : MODE_PRIVATE);
             OutputStreamWriter osw = new OutputStreamWriter(fos)) {
            osw.write(content);
            if (append) {
                Toast.makeText(this, "Текст добавлен в конец файла", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Файл создан/перезаписан", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    //Чтение файла
    private void readFile() {
        String fileName = etFileName.getText().toString().trim();
        if (TextUtils.isEmpty(fileName)) {
            Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
            return;
        }

        File file = new File(getFilesDir(), fileName);
        if (!file.exists()) {
            tvFileContent.setText("[Файл не существует]");
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder content = new StringBuilder();
        try (FileInputStream fis = openFileInput(fileName);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader reader = new BufferedReader(isr)) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            tvFileContent.setText(content.toString().isEmpty() ? "[Файл пуст]" : content.toString());
            Toast.makeText(this, "Файл прочитан", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка чтения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    //Подтверждение удаления через AlertDialog
    private void confirmDeleteFile() {
        String fileName = etFileName.getText().toString().trim();
        if (TextUtils.isEmpty(fileName)) {
            Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
            return;
        }

        File file = new File(getFilesDir(), fileName);
        if (!file.exists()) {
            Toast.makeText(this, "Файл не существует", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Удаление файла")
                .setMessage("Вы действительно хотите удалить файл \"" + fileName + "\"?")
                .setPositiveButton("Да", (dialog, which) -> deleteMyFile(fileName))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteMyFile(String fileName) {
        File file = new File(getFilesDir(), fileName);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                tvFileContent.setText("[Файл удалён]");
                Toast.makeText(this, "Файл удалён", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Не удалось удалить файл", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show();
        }
    }

    //Сохранение состояния при повороте экрана
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(SAVED_TEXT, etFileContent.getText().toString());
        outState.putString(SAVED_FILENAME, etFileName.getText().toString());
    }
}