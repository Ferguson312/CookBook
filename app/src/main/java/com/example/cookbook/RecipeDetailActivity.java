package com.example.cookbook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.io.File;

public class RecipeDetailActivity extends AppCompatActivity {

    private Recipe recipe;
    private int recipeId;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        applyTheme();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recipeId = getIntent().getIntExtra("recipe_id", -1);
        String title = getIntent().getStringExtra("title");
        String description = getIntent().getStringExtra("description");
        int stars = getIntent().getIntExtra("stars", 3);
        String imagePath = getIntent().getStringExtra("imagePath");
        String notes = getIntent().getStringExtra("notes");

        recipe = new Recipe(recipeId, title, description, stars, imagePath, notes);

        TextView titleText = findViewById(R.id.detailTitle);
        TextView starsText = findViewById(R.id.detailStars);
        TextView contentText = findViewById(R.id.detailContent);
        TextView notesText = findViewById(R.id.notesText);
        ImageView fullImage = findViewById(R.id.fullImage);

        titleText.setText(recipe.getTitle());
        StringBuilder starsString = new StringBuilder();
        for (int i = 0; i < recipe.getStars(); i++) starsString.append("★");
        for (int i = recipe.getStars(); i < 5; i++) starsString.append("☆");
        starsText.setText(starsString.toString());
        contentText.setText(recipe.getDescription());

        if (recipe.getNotes() != null && !recipe.getNotes().isEmpty()) {
            notesText.setText("📝 " + recipe.getNotes());
        } else {
            notesText.setText("");
        }

        if (recipe.getImagePath() != null) {
            File imgFile = new File(getFilesDir(), recipe.getImagePath());
            if (imgFile.exists()) {
                fullImage.setImageURI(Uri.fromFile(imgFile));
            } else {
                fullImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            fullImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem editItem = menu.add(Menu.NONE, 1, Menu.NONE, "Редактировать");
        editItem.setIcon(android.R.drawable.ic_menu_edit);
        editItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);

        MenuItem deleteItem = menu.add(Menu.NONE, 2, Menu.NONE, "Удалить");
        deleteItem.setIcon(android.R.drawable.ic_menu_delete);
        deleteItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);

        MenuItem shareItem = menu.add(Menu.NONE, 3, Menu.NONE, "Поделиться");
        shareItem.setIcon(android.R.drawable.ic_menu_share);
        shareItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == 1) {
            Intent intent = new Intent(this, EditRecipeActivity.class);
            intent.putExtra("recipe_id", recipeId);
            intent.putExtra("title", recipe.getTitle());
            intent.putExtra("description", recipe.getDescription());
            intent.putExtra("stars", recipe.getStars());
            intent.putExtra("imagePath", recipe.getImagePath());
            intent.putExtra("notes", recipe.getNotes());
            startActivityForResult(intent, 1);
            return true;
        } else if (id == 2) {
            new AlertDialog.Builder(this)
                    .setTitle("Удаление рецепта")
                    .setMessage("Вы уверены, что хотите удалить рецепт \"" + recipe.getTitle() + "\"?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("delete_recipe_id", recipeId);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
            return true;
        } else if (id == 3) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, recipe.getTitle() + "\n\n" + recipe.getDescription());
            startActivity(Intent.createChooser(shareIntent, "Поделиться рецептом"));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            setResult(RESULT_OK, data);
            finish();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void applyTheme() {
        int accentColor = sharedPreferences.getInt("accent_color", getColor(R.color.primary_orange));
        getWindow().setStatusBarColor(accentColor);
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) toolbar.setBackgroundColor(accentColor);
    }
}