package com.example.cookbook;

import java.io.Serializable;

public class Recipe implements Serializable {
    private int id;
    private String title;
    private String description;
    private int stars;
    private String imagePath;
    private String notes;

    // Конструктор без фото и заметок
    public Recipe(int id, String title, String description, int stars) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.stars = stars;
        this.imagePath = null;
        this.notes = "";
    }

    // Конструктор с фото, без заметок
    public Recipe(int id, String title, String description, int stars, String imagePath) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.stars = stars;
        this.imagePath = imagePath;
        this.notes = "";
    }

    // Полный конструктор (с фото и заметками)
    public Recipe(int id, String title, String description, int stars, String imagePath, String notes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.stars = stars;
        this.imagePath = imagePath;
        this.notes = notes;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getStars() { return stars; }
    public String getImagePath() { return imagePath; }
    public String getNotes() { return notes; }

    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setNotes(String notes) { this.notes = notes; }
}