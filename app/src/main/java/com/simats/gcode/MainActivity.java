package com.simats.gcode;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.simats.gcode.connection.BluetoothDevicesActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Locale;
import com.simats.gcode.auth.LoginActivity;
import com.simats.gcode.settings.SettingsActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "STRICT_DEBUG_MAIN";
    private Uri imageUri; // To store the URI of the image

    // ActivityResultLauncher for taking a picture
    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    Intent intent = new Intent(this, ImagePreviewActivity.class);
                    intent.putExtra("imageUri", imageUri.toString());
                    startActivity(intent);
                }
            }
    );

    // ActivityResultLauncher for picking an image from the gallery
    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    Intent intent = new Intent(this, ImagePreviewActivity.class);
                    intent.putExtra("imageUri", imageUri.toString());
                    startActivity(intent);
                }
            }
    );

    // ActivityResultLauncher for requesting permissions
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            permissions -> {
                boolean allGranted = true;
                for (Boolean granted : permissions.values()) {
                    if (!granted) {
                        allGranted = false;
                        break;
                    }
                }

                if (allGranted) {
                    Log.d(TAG, "Permissions granted");
                } else {
                    Toast.makeText(this, "Permissions are required to use this feature.", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(TAG, "!!! MAIN ACTIVITY ON CREATE !!!");
        
        try {
            setContentView(R.layout.activity_main);
            Log.d(TAG, "Layout set successfully");

            android.view.View logoutButton = findViewById(R.id.logout_button);
            CardView scannerCard = findViewById(R.id.scanner_card);
            CardView mediaCard = findViewById(R.id.media_card);
            CardView bluetoothCard = findViewById(R.id.bluetooth_card);
            CardView settingsCard = findViewById(R.id.settings_card);

            Log.d(TAG, "Views initialized: logout=" + (logoutButton != null) + 
                       ", scanner=" + (scannerCard != null) + 
                       ", media=" + (mediaCard != null));

            if (logoutButton != null) {
                logoutButton.setOnClickListener(v -> {
                    Log.d(TAG, "Logout clicked");
                    SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
                    prefs.edit().clear().apply();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            if (scannerCard != null) {
                scannerCard.setOnClickListener(v -> {
                    Log.d(TAG, "Scanner clicked");
                    if (hasCameraPermission()) {
                        imageUri = createImageUri();
                        if (imageUri != null) {
                            takePictureLauncher.launch(imageUri);
                        }
                    } else {
                        requestCameraPermission();
                    }
                });
            }

            if (mediaCard != null) {
                mediaCard.setOnClickListener(v -> {
                    Log.d(TAG, "Media clicked");
                    if (hasStoragePermissions()) {
                        pickImageLauncher.launch("image/*");
                    } else {
                        requestStoragePermissions();
                    }
                });
            }

            if (bluetoothCard != null) {
                bluetoothCard.setOnClickListener(v -> {
                    Log.d(TAG, "Bluetooth clicked");
                    startActivity(new Intent(MainActivity.this, BluetoothDevicesActivity.class));
                });
            }

            if (settingsCard != null) {
                settingsCard.setOnClickListener(v -> {
                    Log.d(TAG, "Settings clicked");
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                });
            }
            
            Log.d(TAG, "Main Activity initialization finished");

        } catch (Exception e) {
            Log.e(TAG, "CRITICAL ERROR IN MAIN ACTIVITY ONCREATE", e);
        }
    }

    private boolean hasStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionsLauncher.launch(new String[]{Manifest.permission.READ_MEDIA_IMAGES});
        } else {
            requestPermissionsLauncher.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        requestPermissionsLauncher.launch(new String[]{Manifest.permission.CAMERA});
    }

    private Uri createImageUri() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new java.util.Date());
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_" + timeStamp + ".jpg");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                return getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            } else {
                File imagesFolder = new File(getExternalFilesDir(null), "Pictures");
                if (!imagesFolder.exists()) {
                    imagesFolder.mkdirs();
                }
                File image = new File(imagesFolder, "IMG_" + System.currentTimeMillis() + ".jpg");
                return FileProvider.getUriForFile(
                        this,
                        getApplicationContext().getPackageName() + ".provider",
                        image
                );
            }
        } catch (Exception e) {
            Log.e(TAG, "Error creating image URI", e);
            return null;
        }
    }
}
