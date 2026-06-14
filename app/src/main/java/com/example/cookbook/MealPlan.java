package com.example.cookbook;

import java.util.HashMap;

public class MealPlan {
    private HashMap<String, HashMap<String, Integer>> plan; // день -> (приём пищи -> id рецепта)

    public MealPlan() {
        plan = new HashMap<>();
        String[] days = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};
        String[] meals = {"Завтрак", "Обед", "Ужин"};

        for (String day : days) {
            HashMap<String, Integer> dayPlan = new HashMap<>();
            for (String meal : meals) {
                dayPlan.put(meal, -1);
            }
            plan.put(day, dayPlan);
        }
    }

    public void setMeal(String day, String meal, int recipeId) {
        if (plan.containsKey(day) && plan.get(day).containsKey(meal)) {
            plan.get(day).put(meal, recipeId);
        }
    }

    public int getMeal(String day, String meal) {
        if (plan.containsKey(day) && plan.get(day).containsKey(meal)) {
            return plan.get(day).get(meal);
        }
        return -1;
    }

    public HashMap<String, HashMap<String, Integer>> getPlan() {
        return plan;
    }

    public void setPlan(HashMap<String, HashMap<String, Integer>> newPlan) {
        this.plan = newPlan;
    }
}