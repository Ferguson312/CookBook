package com.example.cookbook;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;

public class MealPlanActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private RecipeStorage recipeStorage;
    private ArrayList<Recipe> recipes;
    private MealPlan mealPlan;
    private Gson gson;

    private LinearLayout[] dayLayouts;
    private String[] days = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};
    private int[] dayIds = {R.id.mondayLayout, R.id.tuesdayLayout, R.id.wednesdayLayout,
            R.id.thursdayLayout, R.id.fridayLayout, R.id.saturdayLayout, R.id.sundayLayout};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_plan);

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        recipeStorage = new RecipeStorage(this);
        recipes = recipeStorage.loadRecipes();
        gson = new Gson();

        applyTheme();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("План питания");
        }
        applyThemeToToolbar(toolbar);

        loadMealPlan();

        dayLayouts = new LinearLayout[7];
        for (int i = 0; i < 7; i++) {
            dayLayouts[i] = findViewById(dayIds[i]);
            setupDay(dayLayouts[i], days[i]);
        }

        Button saveButton = findViewById(R.id.savePlanButton);
        saveButton.setOnClickListener(v -> saveMealPlan());

        // Применяем цвет к кнопке после того, как она найдена
        applyThemeToButton(saveButton);
    }

    private void setupDay(LinearLayout dayLayout, String dayName) {
        TextView dayTitle = dayLayout.findViewById(R.id.dayTitle);
        dayTitle.setText(dayName);

        Spinner breakfastSpinner = dayLayout.findViewById(R.id.breakfastSpinner);
        Spinner lunchSpinner = dayLayout.findViewById(R.id.lunchSpinner);
        Spinner dinnerSpinner = dayLayout.findViewById(R.id.dinnerSpinner);

        setupSpinner(breakfastSpinner, dayName, "Завтрак");
        setupSpinner(lunchSpinner, dayName, "Обед");
        setupSpinner(dinnerSpinner, dayName, "Ужин");
    }

    private void setupSpinner(Spinner spinner, String day, String meal) {
        ArrayList<String> recipeNames = new ArrayList<>();
        recipeNames.add("— Не выбрано —");
        for (Recipe recipe : recipes) {
            recipeNames.add(recipe.getTitle());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, recipeNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        int selectedRecipeId = mealPlan.getMeal(day, meal);
        int position = 0;
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == selectedRecipeId) {
                position = i + 1;
                break;
            }
        }
        spinner.setSelection(position);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    mealPlan.setMeal(day, meal, -1);
                } else {
                    mealPlan.setMeal(day, meal, recipes.get(position - 1).getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadMealPlan() {
        String json = sharedPreferences.getString("meal_plan", "");
        if (json.isEmpty()) {
            mealPlan = new MealPlan();
        } else {
            Type type = new TypeToken<HashMap<String, HashMap<String, Integer>>>(){}.getType();
            HashMap<String, HashMap<String, Integer>> savedPlan = gson.fromJson(json, type);
            mealPlan = new MealPlan();
            mealPlan.setPlan(savedPlan);
        }
    }

    private void saveMealPlan() {
        String json = gson.toJson(mealPlan.getPlan());
        sharedPreferences.edit().putString("meal_plan", json).apply();
        Toast.makeText(this, "План питания сохранён!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void applyTheme() {
        int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        getWindow().setStatusBarColor(accentColor);
    }

    private void applyThemeToToolbar(Toolbar toolbar) {
        if (toolbar != null) {
            int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
            toolbar.setBackgroundColor(accentColor);
        }
    }

    // НОВЫЙ МЕТОД: применяет цвет к кнопке
    private void applyThemeToButton(Button button) {
        if (button != null) {
            int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accentColor));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}