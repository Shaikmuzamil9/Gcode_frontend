package com.simats.gcode;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.simats.gcode.gcode.GCodeParametersActivity;

public class ImagePreviewActivity extends AppCompatActivity {

    private ImageView imagePreview;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_preview);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        imagePreview = findViewById(R.id.image_preview_view);
        Button generateGCodeButton = findViewById(R.id.generate_gcode_button);

        String imageUriString = getIntent().getStringExtra("imageUri");
        if (imageUriString != null) {
            imageUri = Uri.parse(imageUriString);
            // Use Glide to load the image asynchronously
            Glide.with(this).load(imageUri).into(imagePreview);
        }

        generateGCodeButton.setOnClickListener(v -> {
            Intent intent = new Intent(ImagePreviewActivity.this, GCodeParametersActivity.class);
            intent.putExtra("imageUri", imageUri.toString());
            startActivity(intent);
        });

    }
}
