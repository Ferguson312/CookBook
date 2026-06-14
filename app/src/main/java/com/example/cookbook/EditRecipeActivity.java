package com.example.cookbook;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class EditRecipeActivity extends AppCompatActivity {

    private EditText titleInput, ingredientsInput, stepsInput, timeInput, notesInput;
    private RatingBar ratingBar;
    private Spinner categorySpinner;
    private TextView ratingValueText;
    private ImageView previewImage;
    private Uri selectedImageUri = null;
    private String oldImagePath = null;
    private int recipeId;
    private SharedPreferences sharedPreferences;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        applyTheme();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Редактирование рецепта");
        }
        applyThemeToToolbar(toolbar);

        titleInput = findViewById(R.id.titleInput);
        ingredientsInput = findViewById(R.id.ingredientsInput);
        stepsInput = findViewById(R.id.stepsInput);
        timeInput = findViewById(R.id.timeInput);
        notesInput = findViewById(R.id.notesInput);
        ratingBar = findViewById(R.id.ratingBar);
        categorySpinner = findViewById(R.id.categorySpinner);
        ratingValueText = findViewById(R.id.ratingValueText);
        previewImage = findViewById(R.id.previewImage);
        Button selectImageButton = findViewById(R.id.selectImageButton);
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setText("Обновить рецепт");

        recipeId = getIntent().getIntExtra("recipe_id", -1);
        String title = getIntent().getStringExtra("title");
        String description = getIntent().getStringExtra("description");
        int stars = getIntent().getIntExtra("stars", 3);
        oldImagePath = getIntent().getStringExtra("imagePath");
        String notes = getIntent().getStringExtra("notes");  // ← загружаем заметки

        titleInput.setText(title);
        ratingBar.setRating(stars);
        ratingValueText.setText("⭐ " + stars);
        if (notes != null) notesInput.setText(notes);  // ← отображаем заметки

        // Парсинг description
        String category = "Горячее";
        String time = "60 мин";
        String ingredients = "";
        String steps = "";
        String[] lines = description.split("\n");
        boolean inIngredients = false, inSteps = false;
        for (String line : lines) {
            if (line.contains("📂 Категория:")) {
                category = line.replace("📂 Категория:", "").trim();
            } else if (line.contains("⏱ Время:")) {
                time = line.replace("⏱ Время:", "").trim();
            } else if (line.contains("🥕 ИНГРЕДИЕНТЫ:")) {
                inIngredients = true;
                inSteps = false;
            } else if (line.contains("👨‍🍳 ПРИГОТОВЛЕНИЕ:")) {
                inIngredients = false;
                inSteps = true;
            } else if (inIngredients && !line.isEmpty()) {
                ingredients += line + "\n";
            } else if (inSteps && !line.isEmpty()) {
                steps += line + "\n";
            }
        }
        ingredientsInput.setText(ingredients.trim());
        stepsInput.setText(steps.trim());
        timeInput.setText(time);

        String[] categories = {"Супы", "Салаты", "Горячее", "Десерты", "Закуски", "Напитки"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        int pos = 0;
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) pos = i;
        }
        categorySpinner.setSelection(pos);

        if (oldImagePath != null) {
            File imgFile = new File(getFilesDir(), oldImagePath);
            if (imgFile.exists()) {
                previewImage.setImageURI(Uri.fromFile(imgFile));
                previewImage.setVisibility(View.VISIBLE);
            }
        }

        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedImageUri = uri;
                previewImage.setImageURI(uri);
                previewImage.setVisibility(View.VISIBLE);
            }
        });

        selectImageButton.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        saveButton.setOnClickListener(v -> updateRecipe());
    }

    private void updateRecipe() {
        String title = titleInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();
        int stars = Math.round(ratingBar.getRating());
        String time = timeInput.getText().toString().trim();
        String ingredients = ingredientsInput.getText().toString().trim();
        String steps = stepsInput.getText().toString().trim();
        String notes = notesInput.getText().toString().trim();  // ← сохраняем заметки

        if (title.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
            Toast.makeText(this, "Заполните название, ингредиенты и шаги", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder starString = new StringBuilder();
        for (int i = 0; i < stars; i++) starString.append("★");
        for (int i = stars; i < 5; i++) starString.append("☆");

        String fullDescription = "📂 Категория: " + category + "\n" +
                "⭐ Рейтинг: " + starString.toString() + "\n" +
                "⏱ Время: " + time + "\n\n" +
                "🥕 ИНГРЕДИЕНТЫ:\n" + ingredients + "\n\n" +
                "👨‍🍳 ПРИГОТОВЛЕНИЕ:\n" + steps;

        String newImagePath = oldImagePath;
        if (selectedImageUri != null) {
            newImagePath = saveImageToInternalStorage(selectedImageUri);
            if (oldImagePath != null) {
                new File(getFilesDir(), oldImagePath).delete();
            }
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("recipe_id", recipeId);
        resultIntent.putExtra("title", title);
        resultIntent.putExtra("description", fullDescription);
        resultIntent.putExtra("stars", stars);
        resultIntent.putExtra("imagePath", newImagePath);
        resultIntent.putExtra("notes", notes);  // ← передаём заметки
        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            String fileName = "images/" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(getFilesDir(), fileName);
            destFile.getParentFile().mkdirs();
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }
            return fileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void applyTheme() {
        int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        getWindow().setStatusBarColor(accentColor);
    }

    private void applyThemeToToolbar(Toolbar toolbar) {
        int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        if (toolbar != null) {
            toolbar.setBackgroundColor(accentColor);
        }
        Button saveButton = findViewById(R.id.saveButton);
        if (saveButton != null) saveButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accentColor));
        Button selectImageButton = findViewById(R.id.selectImageButton);
        if (selectImageButton != null) selectImageButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accentColor));
    }
}