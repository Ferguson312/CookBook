package com.example.cookbook;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes;
    private OnRecipeClickListener clickListener;
    private OnDeleteClickListener deleteListener;
    private int textSize = 16;

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Recipe recipe);
    }

    public RecipeAdapter(List<Recipe> recipes, OnRecipeClickListener clickListener, OnDeleteClickListener deleteListener) {
        this.recipes = recipes;
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    public void setTextSize(int size) {
        this.textSize = size;
        notifyDataSetChanged();
    }

    public void updateRecipes(List<Recipe> newRecipes) {
        this.recipes = newRecipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe_card, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe, clickListener, deleteListener, textSize);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView titleText;
        private final TextView starsText;
        private final TextView categoryText;
        private final TextView timeText;
        private final ImageButton deleteButton;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.recipeImage);
            titleText = itemView.findViewById(R.id.titleText);
            starsText = itemView.findViewById(R.id.starsText);
            categoryText = itemView.findViewById(R.id.categoryText);
            timeText = itemView.findViewById(R.id.timeText);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(Recipe recipe, OnRecipeClickListener clickListener, OnDeleteClickListener deleteListener, int textSize) {
            titleText.setText(recipe.getTitle());
            titleText.setTextSize(textSize + 2);

            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < recipe.getStars(); i++) stars.append("★");
            for (int i = recipe.getStars(); i < 5; i++) stars.append("☆");
            starsText.setText(stars.toString());
            starsText.setTextSize(textSize);

            // Парсинг категории и времени из description
            String desc = recipe.getDescription();
            String category = "Без категории";
            String time = "0";
            String[] lines = desc.split("\n");
            for (String line : lines) {
                if (line.contains("📂 Категория:")) {
                    category = line.replace("📂 Категория:", "").trim();
                } else if (line.contains("⏱ Время:")) {
                    time = line.replace("⏱ Время:", "").trim();
                    if (time.matches("\\d+")) time += " мин";
                }
            }
            categoryText.setText(category);
            categoryText.setTextSize(textSize - 2);
            timeText.setText("⏱ " + time);
            timeText.setTextSize(textSize - 2);

            // Загрузка изображения
            if (recipe.getImagePath() != null) {
                File imgFile = new File(itemView.getContext().getFilesDir(), recipe.getImagePath());
                if (imgFile.exists()) {
                    imageView.setImageURI(Uri.fromFile(imgFile));
                } else {
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            itemView.setOnClickListener(v -> clickListener.onRecipeClick(recipe));
            deleteButton.setOnClickListener(v -> deleteListener.onDeleteClick(recipe));
        }
    }
}