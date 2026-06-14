package com.example.cookbook;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class RecipeStorage {
    private static final String PREF_NAME = "cookbook_prefs";
    private static final String KEY_RECIPES = "recipes_list";
    private static final String KEY_NEXT_ID = "next_id";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public RecipeStorage(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Сохраняем список рецептов
    public void saveRecipes(ArrayList<Recipe> recipes) {
        String json = gson.toJson(recipes);
        sharedPreferences.edit().putString(KEY_RECIPES, json).apply();
    }

    // Загружаем список рецептов
    public ArrayList<Recipe> loadRecipes() {
        String json = sharedPreferences.getString(KEY_RECIPES, "");
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Recipe>>(){}.getType();
        return gson.fromJson(json, type);
    }

    // Сохраняем следующий ID
    public void saveNextId(int nextId) {
        sharedPreferences.edit().putInt(KEY_NEXT_ID, nextId).apply();
    }

    // Загружаем следующий ID
    public int loadNextId() {
        return sharedPreferences.getInt(KEY_NEXT_ID, 1);
    }
}