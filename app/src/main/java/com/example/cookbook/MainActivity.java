package com.example.cookbook;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Recipe> recipes = new ArrayList<>();
    private ArrayList<Recipe> filteredRecipes = new ArrayList<>();
    private int nextId = 1;
    private RecipeStorage storage;
    private RecipeAdapter adapter;
    private SharedPreferences sharedPreferences;
    private Spinner categoryFilterSpinner;
    private Spinner timeFilterSpinner;
    private Spinner sortSpinner;
    private EditText searchInput;
    private LinearLayout filtersPanel;
    private ImageButton toggleFiltersButton;
    private String currentCategoryFilter = "Все";
    private String currentTimeFilter = "Все";
    private String currentSort = "name_asc";
    private String currentSearchQuery = "";
    private ArrayList<String> categories = new ArrayList<>();

    private static final int ADD_RECIPE_REQUEST = 1;
    private static final int VIEW_RECIPE_REQUEST = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        applyTheme();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        applyThemeToToolbar(toolbar);

        storage = new RecipeStorage(this);
        loadSavedRecipes();

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        int themeColor = getCurrentThemeColor();
        int textSize = sharedPreferences.getInt("text_size", 16);
        boolean compactMode = sharedPreferences.getBoolean("compact_mode", false);

        adapter = new RecipeAdapter(filteredRecipes, recipe -> {
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            intent.putExtra("recipe_id", recipe.getId());
            intent.putExtra("title", recipe.getTitle());
            intent.putExtra("description", recipe.getDescription());
            intent.putExtra("stars", recipe.getStars());
            intent.putExtra("imagePath", recipe.getImagePath());
            intent.putExtra("notes", recipe.getNotes());
            startActivityForResult(intent, VIEW_RECIPE_REQUEST);
        }, recipe -> {
            recipes.remove(recipe);
            saveAllData();
            updateCategories();
            applyFilters();
            Toast.makeText(this, "Рецепт удалён", Toast.LENGTH_SHORT).show();
        });

        adapter.setTextSize(textSize);
        recyclerView.setAdapter(adapter);

        if (compactMode) {
            recyclerView.setPadding(8, 8, 8, 8);
        }

        searchInput = findViewById(R.id.searchInput);
        setupSearch();

        categoryFilterSpinner = findViewById(R.id.categoryFilterSpinner);
        setupCategoryFilter();

        timeFilterSpinner = findViewById(R.id.timeFilterSpinner);
        setupTimeFilter();

        sortSpinner = findViewById(R.id.sortSpinner);
        setupSortSpinner();

        filtersPanel = findViewById(R.id.filtersPanel);
        toggleFiltersButton = findViewById(R.id.toggleFiltersButton);
        toggleFiltersButton.setOnClickListener(v -> {
            if (filtersPanel.getVisibility() == View.GONE) {
                filtersPanel.setVisibility(View.VISIBLE);
                toggleFiltersButton.setImageResource(android.R.drawable.arrow_up_float);
            } else {
                filtersPanel.setVisibility(View.GONE);
                toggleFiltersButton.setImageResource(android.R.drawable.arrow_down_float);
            }
        });

        Button clearFilterButton = findViewById(R.id.clearFilterButton);
        clearFilterButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(themeColor));
        clearFilterButton.setOnClickListener(v -> {
            currentCategoryFilter = "Все";
            currentTimeFilter = "Все";
            currentSearchQuery = "";
            currentSort = "name_asc";
            searchInput.setText("");
            if (categoryFilterSpinner != null) {
                categoryFilterSpinner.setSelection(0);
            }
            if (timeFilterSpinner != null) {
                timeFilterSpinner.setSelection(0);
            }
            if (sortSpinner != null) {
                sortSpinner.setSelection(0);
            }
            applyFilters();
            Toast.makeText(this, "Фильтры сброшены", Toast.LENGTH_SHORT).show();
        });

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setBackgroundTintList(android.content.res.ColorStateList.valueOf(themeColor));
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddRecipeActivity.class);
            startActivityForResult(intent, ADD_RECIPE_REQUEST);
        });

        applyFilters();
    }

    private void addTestRecipes() {
        String[][] testRecipes = {
                // Название, категория, ингредиенты, шаги, время, звёзды
                {"Борщ", "Супы", "Свекла - 1 шт\nКапуста - 200г\nКартошка - 3 шт\nМорковь - 1 шт\nЛук - 1 шт\nТоматная паста",
                        "1. Нарезать овощи\n2. Сварить бульон\n3. Обжарить свеклу с морковью\n4. Добавить всё в кастрюлю\n5. Варить 30 минут", "90 мин", "4"},
                {"Солянка", "Супы", "Говядина - 300г\nКолбаса - 200г\nОгурцы солёные - 3 шт\nМаслины - 100г\nЛимон",
                        "1. Сварить мясной бульон\n2. Нарезать колбасу и огурцы\n3. Обжарить с томатной пастой\n4. Добавить в бульон\n5. Подавать с лимоном", "120 мин", "5"},
                {"Салат Цезарь", "Салаты", "Курица - 200г\nСалат Айсберг - 1 шт\nПомидоры черри - 100г\nСухарики - 50г\nПармезан - 50г\nСоус Цезарь",
                        "1. Обжарить курицу\n2. Порвать салат\n3. Смешать все ингредиенты\n4. Полить соусом\n5. Посыпать пармезаном", "20 мин", "4"},
                {"Греческий салат", "Салаты", "Огурцы - 2 шт\nПомидоры - 2 шт\nПерец болгарский - 1 шт\nФета - 150г\nМаслины - 100г\nОливковое масло",
                        "1. Нарезать овощи кубиками\n2. Добавить фету и маслины\n3. Заправить оливковым маслом", "15 мин", "5"},
                {"Стейк с овощами", "Горячее", "Говядина - 300г\nКартофель - 2 шт\nБрокколи - 100г\nМасло сливочное - 30г\nРозмарин",
                        "1. Обжарить стейк по 3 минуты с каждой стороны\n2. Запечь картофель и брокколи\n3. Подавать с маслом и розмарином", "40 мин", "5"},
                {"Паста Карбонара", "Горячее", "Спагетти - 200г\nБекон - 100г\nЯйцо - 2 шт\nПармезан - 50г\nСливки - 100мл",
                        "1. Сварить спагетти\n2. Обжарить бекон\n3. Смешать яйца с сыром и сливками\n4. Соединить с пастой", "25 мин", "4"},
                {"Панкейки", "Десерты", "Мука - 150г\nМолоко - 200мл\nЯйцо - 1 шт\nСахар - 30г\nРазрыхлитель - 5г",
                        "1. Смешать сухие ингредиенты\n2. Добавить молоко и яйцо\n3. Жарить на сковороде с двух сторон\n4. Подавать с мёдом", "20 мин", "5"},
                {"Тирамису", "Десерты", "Печенье Савоярди - 200г\nМаскарпоне - 250г\nЯйцо - 3 шт\nСахар - 100г\nКофе - 200мл\nКакао",
                        "1. Отделить белки от желтков\n2. Взбить желтки с сахаром, добавить маскарпоне\n3. Взбить белки в пену\n4. Соединить массы\n5. Слоями выложить печенье и крем\n6. Посыпать какао", "60 мин", "5"},
                {"Сырники", "Десерты", "Творог - 400г\nЯйцо - 1 шт\nМука - 3 ст.л.\nСахар - 2 ст.л.\nСоль - щепотка",
                        "1. Смешать все ингредиенты\n2. Сформировать сырники\n3. Обжарить на сковороде\n4. Подавать со сметаной", "25 мин", "4"},
                {"Брускетта", "Закуски", "Батон - 100г\nПомидоры - 2 шт\nЧеснок - 1 зубчик\nОливковое масло - 20мл\nБазилик",
                        "1. Подсушить батон\n2. Натереть чесноком\n3. Порезать помидоры\n4. Выложить на хлеб\n5. Полить маслом", "10 мин", "4"},
                {"Оливье", "Салаты", "Колбаса варёная - 300г\nКартофель - 4 шт\nМорковь - 2 шт\nЯйцо - 4 шт\nГорошек - 1 банка\nОгурец - 2 шт\nМайонез",
                        "1. Отварить картофель, морковь, яйца\n2. Нарезать все кубиками\n3. Добавить горошек и майонез\n4. Перемешать", "40 мин", "4"},
                {"Мохито", "Напитки", "Лайм - 1 шт\nМята - 5 листьев\nСахар - 2 ч.л.\nГазированная вода - 200мл\nЛёд",
                        "1. Размять мяту с сахаром\n2. Выжать сок лайма\n3. Добавить лёд и воду", "5 мин", "5"},
                {"Глинтвейн", "Напитки", "Красное вино - 750мл\nАпельсин - 1 шт\nКорица - 1 палочка\nГвоздика - 3 шт\nИмбирь - 10г",
                        "1. Нагреть вино со специями\n2. Добавить апельсин\n3. Не доводить до кипения\n4. Подавать горячим", "15 мин", "5"},
                {"Морс", "Напитки", "Клюква - 300г\nСахар - 100г\nВода - 1.5л",
                        "1. Размять клюкву\n2. Сварить сироп\n3. Смешать с клюквой\n4. Процедить", "20 мин", "4"},
                {"Капучино", "Напитки", "Кофе эспрессо - 50мл\nМолоко - 100мл\nСахар по вкусу",
                        "1. Сварить эспрессо\n2. Вспенить молоко\n3. Соединить в чашке\n4. Посыпать корицей", "10 мин", "5"}
        };

        for (String[] data : testRecipes) {
            String title = data[0];
            String category = data[1];
            String ingredients = data[2];
            String steps = data[3];
            String time = data[4];
            int stars = Integer.parseInt(data[5]);

            StringBuilder starString = new StringBuilder();
            for (int i = 0; i < stars; i++) starString.append("★");
            for (int i = stars; i < 5; i++) starString.append("☆");

            String fullDescription = "📂 Категория: " + category + "\n" +
                    "⭐ Рейтинг: " + starString.toString() + "\n" +
                    "⏱ Время: " + time + "\n\n" +
                    "🥕 ИНГРЕДИЕНТЫ:\n" + ingredients + "\n\n" +
                    "👨‍🍳 ПРИГОТОВЛЕНИЕ:\n" + steps;

            Recipe recipe = new Recipe(nextId, title, fullDescription, stars, null, "");
            recipes.add(recipe);
            nextId++;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
        applyThemeToToolbar(findViewById(R.id.toolbar));
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из приложения?")
                .setPositiveButton("Да", (dialog, which) -> finishAffinity())
                .setNegativeButton("Нет", null)
                .show();
    }

    private void applyTheme() {
        int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(accentColor);
            getWindow().setNavigationBarColor(accentColor);
        }
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) toolbar.setBackgroundColor(accentColor);
    }

    private void applyThemeToToolbar(Toolbar toolbar) {
        if (toolbar != null) {
            int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
            toolbar.setBackgroundColor(accentColor);
        }
    }

    private int getCurrentThemeColor() {
        return sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategoryFilter() {
        updateCategories();
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoryFilterSpinner.setAdapter(spinnerAdapter);
        categoryFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategoryFilter = categories.get(position);
                applyFilters();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupTimeFilter() {
        String[] timeRanges = {"Все", "До 15 мин", "15-30 мин", "30-60 мин", "Больше 60 мин"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeRanges);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeFilterSpinner.setAdapter(adapter);
        timeFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentTimeFilter = timeRanges[position];
                applyFilters();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSortSpinner() {
        String[] sortOptions = {"По названию (А-Я)", "По названию (Я-А)", "По рейтингу (высокий)", "По рейтингу (низкий)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(adapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: currentSort = "name_asc"; break;
                    case 1: currentSort = "name_desc"; break;
                    case 2: currentSort = "rating_desc"; break;
                    case 3: currentSort = "rating_asc"; break;
                }
                applyFilters();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateCategories() {
        categories.clear();
        categories.add("Все");
        for (Recipe recipe : recipes) {
            String category = extractCategory(recipe.getDescription());
            if (!categories.contains(category) && category != null && !category.isEmpty()) {
                categories.add(category);
            }
        }
    }

    private String extractCategory(String description) {
        if (description == null) return "Без категории";
        String[] lines = description.split("\n");
        for (String line : lines) {
            if (line.contains("📂 Категория:")) {
                String cat = line.replace("📂 Категория:", "").trim();
                if (!cat.isEmpty()) return cat;
            }
        }
        return "Без категории";
    }

    private int extractTimeMinutes(String description) {
        if (description == null) return 0;
        String[] lines = description.split("\n");
        for (String line : lines) {
            if (line.contains("⏱ Время:")) {
                String timeStr = line.replace("⏱ Время:", "").trim();
                return parseTimeToMinutes(timeStr);
            }
        }
        return 0;
    }

    private int parseTimeToMinutes(String timeStr) {
        if (timeStr.isEmpty()) return 0;
        int minutes = 0;
        if (timeStr.contains("ч")) {
            String hoursPart = timeStr.substring(0, timeStr.indexOf("ч")).trim();
            minutes += Integer.parseInt(hoursPart) * 60;
        }
        if (timeStr.contains("мин")) {
            String minsPart;
            if (timeStr.contains("ч")) {
                minsPart = timeStr.substring(timeStr.indexOf("ч") + 1, timeStr.indexOf("мин")).trim();
            } else {
                minsPart = timeStr.substring(0, timeStr.indexOf("мин")).trim();
            }
            if (!minsPart.isEmpty()) minutes += Integer.parseInt(minsPart);
        }
        if (minutes == 0 && timeStr.matches("\\d+")) minutes = Integer.parseInt(timeStr);
        return minutes;
    }

    private void applyFilters() {
        if (adapter == null) return;
        filteredRecipes.clear();
        if (recipes.isEmpty()) {
            adapter.updateRecipes(filteredRecipes);
            updateTitleCount();
            return;
        }
        for (Recipe recipe : recipes) {
            String category = extractCategory(recipe.getDescription());
            int timeMinutes = extractTimeMinutes(recipe.getDescription());
            boolean matchesCategory = currentCategoryFilter.equals("Все") || category.equals(currentCategoryFilter);
            boolean matchesTime = true;
            switch (currentTimeFilter) {
                case "До 15 мин": matchesTime = timeMinutes <= 15 && timeMinutes > 0; break;
                case "15-30 мин": matchesTime = timeMinutes > 15 && timeMinutes <= 30; break;
                case "30-60 мин": matchesTime = timeMinutes > 30 && timeMinutes <= 60; break;
                case "Больше 60 мин": matchesTime = timeMinutes > 60; break;
                default: matchesTime = true;
            }
            boolean matchesSearch = currentSearchQuery.isEmpty() ||
                    recipe.getTitle().toLowerCase(Locale.getDefault()).contains(currentSearchQuery.toLowerCase(Locale.getDefault()));
            if (matchesCategory && matchesTime && matchesSearch) filteredRecipes.add(recipe);
        }
        switch (currentSort) {
            case "name_asc": filteredRecipes.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle())); break;
            case "name_desc": filteredRecipes.sort((a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle())); break;
            case "rating_desc": filteredRecipes.sort((a, b) -> Integer.compare(b.getStars(), a.getStars())); break;
            case "rating_asc": filteredRecipes.sort((a, b) -> Integer.compare(a.getStars(), b.getStars())); break;
            default: filteredRecipes.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        }
        adapter.updateRecipes(filteredRecipes);
        updateTitleCount();
    }

    private void updateTitleCount() {
        int activeFilters = 0;
        if (!currentCategoryFilter.equals("Все")) activeFilters++;
        if (!currentTimeFilter.equals("Все")) activeFilters++;
        if (!currentSearchQuery.isEmpty()) activeFilters++;
        if (!currentSort.equals("name_asc")) activeFilters++;
        String title = "Мои рецепты (" + filteredRecipes.size() + ")";
        if (activeFilters > 0) title += " • фильтр: " + activeFilters;
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem planItem = menu.add("План питания");
        planItem.setIcon(android.R.drawable.ic_menu_week);
        planItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        planItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(MainActivity.this, MealPlanActivity.class));
            return true;
        });
        MenuItem settingsItem = menu.add("Настройки");
        settingsItem.setIcon(android.R.drawable.ic_menu_preferences);
        settingsItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        settingsItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            return true;
        });
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_RECIPE_REQUEST && resultCode == RESULT_OK) {
            String title = data.getStringExtra("title");
            String description = data.getStringExtra("description");
            int stars = data.getIntExtra("stars", 3);
            String imagePath = data.getStringExtra("imagePath");
            Recipe newRecipe = new Recipe(nextId, title, description, stars, imagePath, "");
            recipes.add(newRecipe);
            nextId++;
            saveAllData();
            updateCategories();
            applyFilters();
            Toast.makeText(this, R.string.recipe_added, Toast.LENGTH_SHORT).show();
        }
        if (requestCode == VIEW_RECIPE_REQUEST && resultCode == RESULT_OK) {
            int deleteId = data.getIntExtra("delete_recipe_id", -1);
            if (deleteId != -1) {
                for (int i = 0; i < recipes.size(); i++) {
                    if (recipes.get(i).getId() == deleteId) {
                        recipes.remove(i);
                        break;
                    }
                }
                saveAllData();
                updateCategories();
                applyFilters();
                Toast.makeText(this, "Рецепт удалён", Toast.LENGTH_SHORT).show();
            } else {
                int recipeId = data.getIntExtra("recipe_id", -1);
                String title = data.getStringExtra("title");
                String description = data.getStringExtra("description");
                int stars = data.getIntExtra("stars", 3);
                String imagePath = data.getStringExtra("imagePath");
                String notes = data.getStringExtra("notes");  // ← получаем заметки
                for (int i = 0; i < recipes.size(); i++) {
                    if (recipes.get(i).getId() == recipeId) {
                        recipes.set(i, new Recipe(recipeId, title, description, stars, imagePath, notes));
                        break;
                    }
                }
                saveAllData();
                updateCategories();
                applyFilters();
                Toast.makeText(this, "Рецепт обновлён!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadSavedRecipes() {
        recipes = storage.loadRecipes();
        nextId = storage.loadNextId();
        if (recipes.isEmpty()) {
            addTestRecipes();
            saveAllData();
        }
        updateCategories();
    }

    private void saveAllData() {
        storage.saveRecipes(recipes);
        storage.saveNextId(nextId);
    }
}