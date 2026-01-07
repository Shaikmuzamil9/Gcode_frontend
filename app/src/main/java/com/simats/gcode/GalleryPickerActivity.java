package com.simats.gcode;

import android.Manifest;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GalleryPickerActivity extends AppCompatActivity {

    private static final String TAG = "GalleryPickerActivity";
    private RecyclerView galleryRecyclerView;
    private GalleryAdapter galleryAdapter;

    // This launcher handles the result of the permission request.
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
                // Directly inspect the results from the permission dialog.
                boolean isGranted = false;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
                    // On Android 14+, access is granted if either full or partial permission is given.
                    isGranted = permissions.getOrDefault(Manifest.permission.READ_MEDIA_IMAGES, false) ||
                                permissions.getOrDefault(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED, false);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13
                    isGranted = permissions.getOrDefault(Manifest.permission.READ_MEDIA_IMAGES, false);
                } else { // Pre-Android 13
                    isGranted = permissions.getOrDefault(Manifest.permission.READ_EXTERNAL_STORAGE, false);
                }

                if (isGranted) {
                    // If permission was granted in the dialog, load images.
                    loadImages();
                } else {
                    // If permissions were denied, inform the user and close the activity.
                    Toast.makeText(this, "Storage permissions are required to select images.", Toast.LENGTH_LONG).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery_picker);

        Toolbar toolbar = findViewById(R.id.toolbar_gallery);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        galleryRecyclerView = findViewById(R.id.gallery_recycler_view);
        galleryRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));

        Button selectImageButton = findViewById(R.id.select_image_button);
        selectImageButton.setOnClickListener(v -> {
            if (galleryAdapter != null) {
                Uri selectedImage = galleryAdapter.getSelectedImage();
                if (selectedImage != null) {
                    navigateToConfirmation(selectedImage);
                } else {
                    Toast.makeText(this, "Please select an image.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Cannot select image. Permissions not granted.", Toast.LENGTH_SHORT).show();
            }
        });

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check permissions every time the activity resumes.
        if (hasStoragePermissions()) {
            loadImages();
        } else {
            // If permissions are not granted, request them.
            requestStoragePermissions();
        }
    }

    /**
     * Checks if the necessary storage permissions have already been granted.
     */
    private boolean hasStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else { // Pre-Android 13
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    /**
     * Requests the appropriate storage permissions based on the Android version.
     */
    private void requestStoragePermissions() {
        String[] permissionsToRequest;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            permissionsToRequest = new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED};
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13
            permissionsToRequest = new String[]{Manifest.permission.READ_MEDIA_IMAGES};
        } else { // Pre-Android 13
            permissionsToRequest = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        }
        requestPermissionsLauncher.launch(permissionsToRequest);
    }

    private void loadImages() {
        Log.d(TAG, "Loading images from storage.");
        List<Uri> imageUris = new ArrayList<>();
        String[] projection = {MediaStore.Images.Media._ID};
        String sortOrder = MediaStore.Images.Media.DATE_TAKEN + " DESC";

        try (Cursor cursor = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
        )) {
            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    Uri contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    imageUris.add(contentUri);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading images.", e);
            Toast.makeText(this, "Error loading images.", Toast.LENGTH_SHORT).show();
        }

        if (imageUris.isEmpty()) {
            Log.w(TAG, "No images found or access was denied for all images.");
        }
        
        galleryAdapter = new GalleryAdapter(this, imageUris);
        galleryRecyclerView.setAdapter(galleryAdapter);
    }

    public void navigateToConfirmation(Uri imageUri) {
        Intent intent = new Intent(this, ImagePreviewActivity.class);
        intent.putExtra("imageUri", imageUri.toString());
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
        finish();
    }
}
