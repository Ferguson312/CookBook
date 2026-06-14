package com.example.cookbook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private RadioGroup themeRadioGroup;
    private SeekBar textSizeSeekBar;
    private TextView textSizePreview;
    private CheckBox compactModeCheckbox;
    private Button saveButton;
    private Button colorPickerButton;
    private View colorPreview;
    private int selectedColor;
    private int originalColor;  // ← сохраняем исходный цвет
    private LinearLayout customColorLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Настройки");
            }
        }

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        selectedColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        originalColor = selectedColor;  // ← запоминаем исходный цвет

        themeRadioGroup = findViewById(R.id.themeRadioGroup);
        textSizeSeekBar = findViewById(R.id.textSizeSeekBar);
        textSizePreview = findViewById(R.id.textSizePreview);
        compactModeCheckbox = findViewById(R.id.compactModeCheckbox);
        saveButton = findViewById(R.id.saveSettingsButton);
        colorPickerButton = findViewById(R.id.colorPickerButton);
        colorPreview = findViewById(R.id.colorPreview);
        customColorLayout = findViewById(R.id.customColorLayout);

        loadSettings();
        applyThemeToViews();

        colorPreview.setBackgroundColor(selectedColor);

        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.themeOrange) {
                selectedColor = getColor(R.color.primary_orange);
                colorPreview.setBackgroundColor(selectedColor);
                customColorLayout.setVisibility(View.GONE);
                applyThemeToViews();  // ← это нужно убрать, если не хотите менять до сохранения
            } else if (checkedId == R.id.themeGreen) {
                selectedColor = getColor(R.color.primary_green);
                colorPreview.setBackgroundColor(selectedColor);
                customColorLayout.setVisibility(View.GONE);
                applyThemeToViews();
            } else if (checkedId == R.id.themeBurgundy) {
                selectedColor = getColor(R.color.primary_burgundy);
                colorPreview.setBackgroundColor(selectedColor);
                customColorLayout.setVisibility(View.GONE);
                applyThemeToViews();
            } else if (checkedId == R.id.themeCustom) {
                customColorLayout.setVisibility(View.VISIBLE);
                applyThemeToViews();
            }
        });

        colorPickerButton.setOnClickListener(v -> showColorPickerDialog());

        textSizeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textSizePreview.setTextSize(progress);
                textSizePreview.setText("Заголовок (размер: " + (progress + 4) + ")\n" +
                        "Обычный текст (размер: " + progress + ")\n" +
                        "Мелкий текст (размер: " + Math.max(8, progress - 2) + ")");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        saveButton.setOnClickListener(v -> saveSettings());
    }

    private void showColorPickerDialog() {
        ColorPickerDialog colorPicker = new ColorPickerDialog(this, selectedColor, color -> {
            selectedColor = color;
            colorPreview.setBackgroundColor(selectedColor);
            // УБИРАЕМ applyThemeToViews() и сохранение в SharedPreferences!
            // Цвет НЕ ДОЛЖЕН применяться до нажатия "Сохранить настройки"
        });
        colorPicker.show();
    }

    private void loadSettings() {
        String savedTheme = sharedPreferences.getString("theme", "orange");
        switch (savedTheme) {
            case "orange":
                themeRadioGroup.check(R.id.themeOrange);
                selectedColor = getColor(R.color.primary_orange);
                customColorLayout.setVisibility(View.GONE);
                break;
            case "green":
                themeRadioGroup.check(R.id.themeGreen);
                selectedColor = getColor(R.color.primary_green);
                customColorLayout.setVisibility(View.GONE);
                break;
            case "burgundy":
                themeRadioGroup.check(R.id.themeBurgundy);
                selectedColor = getColor(R.color.primary_burgundy);
                customColorLayout.setVisibility(View.GONE);
                break;
            default:
                themeRadioGroup.check(R.id.themeCustom);
                customColorLayout.setVisibility(View.VISIBLE);
                break;
        }

        int textSize = sharedPreferences.getInt("text_size", 16);
        textSizeSeekBar.setProgress(textSize);
        textSizePreview.setTextSize(textSize);
        textSizePreview.setText("Заголовок (размер: " + (textSize + 4) + ")\n" +
                "Обычный текст (размер: " + textSize + ")\n" +
                "Мелкий текст (размер: " + Math.max(8, textSize - 2) + ")");

        boolean compactMode = sharedPreferences.getBoolean("compact_mode", false);
        compactModeCheckbox.setChecked(compactMode);
    }

    private void applyThemeToViews() {
        getWindow().setStatusBarColor(selectedColor);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setBackgroundColor(selectedColor);
        }

        Button saveButton = findViewById(R.id.saveSettingsButton);
        if (saveButton != null) {
            saveButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selectedColor));
        }

        if (colorPickerButton != null) {
            colorPickerButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selectedColor));
        }
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        int selectedThemeId = themeRadioGroup.getCheckedRadioButtonId();
        String selectedTheme = "custom";
        if (selectedThemeId == R.id.themeOrange) {
            selectedTheme = "orange";
            selectedColor = getColor(R.color.primary_orange);
        } else if (selectedThemeId == R.id.themeGreen) {
            selectedTheme = "green";
            selectedColor = getColor(R.color.primary_green);
        } else if (selectedThemeId == R.id.themeBurgundy) {
            selectedTheme = "burgundy";
            selectedColor = getColor(R.color.primary_burgundy);
        }

        editor.putString("theme", selectedTheme);
        editor.putInt("accent_color", selectedColor);
        editor.putInt("text_size", textSizeSeekBar.getProgress());
        editor.putBoolean("compact_mode", compactModeCheckbox.isChecked());
        editor.apply();

        Toast.makeText(this, "Настройки сохранены! Приложение будет перезапущено", Toast.LENGTH_LONG).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}