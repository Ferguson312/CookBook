package com.example.cookbook;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

public class ColorPickerDialog extends Dialog {

    private int currentColor;
    private OnColorSelectedListener listener;
    private int accentColor;

    private View colorPreview;
    private SeekBar redSeekBar, greenSeekBar, blueSeekBar;
    private EditText redInput, greenInput, blueInput;
    private Button applyButton, cancelButton;

    private boolean isUpdating = false;

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    public ColorPickerDialog(@NonNull Context context, int initialColor, OnColorSelectedListener listener) {
        super(context);
        this.currentColor = initialColor;
        this.listener = listener;

        SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        this.accentColor = prefs.getInt("accent_color", ContextCompat.getColor(context, R.color.primary_orange));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_color_picker);

        colorPreview = findViewById(R.id.colorPreview);
        redSeekBar = findViewById(R.id.redSeekBar);
        greenSeekBar = findViewById(R.id.greenSeekBar);
        blueSeekBar = findViewById(R.id.blueSeekBar);
        redInput = findViewById(R.id.redInput);
        greenInput = findViewById(R.id.greenInput);
        blueInput = findViewById(R.id.blueInput);
        applyButton = findViewById(R.id.buttonApplyColor);
        cancelButton = findViewById(R.id.buttonCancel);

        applyButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accentColor));
        cancelButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accentColor));

        updateUIFromColor(currentColor);

        SeekBar.OnSeekBarChangeListener seekBarListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    isUpdating = true;
                    int red = redSeekBar.getProgress();
                    int green = greenSeekBar.getProgress();
                    int blue = blueSeekBar.getProgress();
                    currentColor = Color.rgb(red, green, blue);
                    colorPreview.setBackgroundColor(currentColor);
                    redInput.setText(String.valueOf(red));
                    greenInput.setText(String.valueOf(green));
                    blueInput.setText(String.valueOf(blue));
                    isUpdating = false;
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        redSeekBar.setOnSeekBarChangeListener(seekBarListener);
        greenSeekBar.setOnSeekBarChangeListener(seekBarListener);
        blueSeekBar.setOnSeekBarChangeListener(seekBarListener);

        TextWatcher textWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating) return;
                try {
                    isUpdating = true;
                    int red = Integer.parseInt(redInput.getText().toString());
                    int green = Integer.parseInt(greenInput.getText().toString());
                    int blue = Integer.parseInt(blueInput.getText().toString());

                    red = Math.max(0, Math.min(255, red));
                    green = Math.max(0, Math.min(255, green));
                    blue = Math.max(0, Math.min(255, blue));

                    currentColor = Color.rgb(red, green, blue);
                    colorPreview.setBackgroundColor(currentColor);

                    redSeekBar.setProgress(red);
                    greenSeekBar.setProgress(green);
                    blueSeekBar.setProgress(blue);
                } catch (NumberFormatException ignored) {
                } finally {
                    isUpdating = false;
                }
            }
        };

        redInput.addTextChangedListener(textWatcher);
        greenInput.addTextChangedListener(textWatcher);
        blueInput.addTextChangedListener(textWatcher);

        applyButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onColorSelected(currentColor);
            }
            dismiss();
        });

        cancelButton.setOnClickListener(v -> dismiss());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (getWindow() != null) {
            int width = (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.92);
            getWindow().setLayout(width, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void updateUIFromColor(int color) {
        isUpdating = true;
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);

        redSeekBar.setProgress(red);
        greenSeekBar.setProgress(green);
        blueSeekBar.setProgress(blue);

        redInput.setText(String.valueOf(red));
        greenInput.setText(String.valueOf(green));
        blueInput.setText(String.valueOf(blue));

        colorPreview.setBackgroundColor(color);
        isUpdating = false;
    }
}