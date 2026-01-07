package com.simats.gcode.tutorial;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;
import com.simats.gcode.MainActivity;
import com.simats.gcode.R;

public class TutorialActivity extends AppCompatActivity {

    private static final String TAG = "STRICT_DEBUG";

    private ViewPager2 viewPager;
    private Button nextButton;
    private android.view.View rootLayout;
    private List<TutorialSlide> tutorialSlides;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(TAG, "!!! ON CREATE CALLED !!!");

        try {
            setContentView(R.layout.activity_tutorial);
            Log.d(TAG, "Layout inflated successfully");

            viewPager = findViewById(R.id.view_pager_tutorial);
            nextButton = findViewById(R.id.next_button);
            TextView skipButton = findViewById(R.id.skip_button);
            TabLayout tabLayout = findViewById(R.id.tab_layout_dots);
            rootLayout = findViewById(R.id.tutorial_root_layout);
            
            Log.d(TAG, "Views found: viewPager=" + (viewPager != null) + ", root=" + (rootLayout != null));

            setupSlides();
            Log.d(TAG, "Slides setup: count=" + tutorialSlides.size());

            TutorialPagerAdapter adapter = new TutorialPagerAdapter(this, tutorialSlides);
            viewPager.setAdapter(adapter);
            Log.d(TAG, "Adapter attached to ViewPager");

            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {}).attach();
            Log.d(TAG, "TabLayoutMediator attached");

            viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    updateUI(position);
                }
            });

            // Set initial state for page 0
            updateUI(0);

            if (nextButton != null) {
                nextButton.setOnClickListener(v -> {
                    int current = viewPager.getCurrentItem();
                    if (current < tutorialSlides.size() - 1) {
                        viewPager.setCurrentItem(current + 1);
                    } else {
                        completeTutorial();
                    }
                });
            }

            if (skipButton != null) {
                skipButton.setOnClickListener(v -> completeTutorial());
            }

        } catch (Throwable t) {
            Log.e(TAG, "CRITICAL ERROR IN ONCREATE", t);
        }
    }

    private void updateUI(int position) {
        if (rootLayout == null || nextButton == null) return;
        
        try {
            int blueBg = ContextCompat.getColor(this, R.color.tutorial_blue_bg);
            int blueBtn = ContextCompat.getColor(this, R.color.tutorial_blue_btn);
            int greenBg = ContextCompat.getColor(this, R.color.tutorial_green_bg);
            int greenBtn = ContextCompat.getColor(this, R.color.tutorial_green_btn);

            if (position % 2 == 0) {
                rootLayout.setBackgroundColor(blueBg);
                nextButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blueBtn));
            } else {
                rootLayout.setBackgroundColor(greenBg);
                nextButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(greenBtn));
            }

            if (position == tutorialSlides.size() - 1) {
                nextButton.setText("Get Started");
            } else {
                nextButton.setText("Next");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating UI for position " + position, e);
        }
    }

    private void setupSlides() {
        tutorialSlides = new ArrayList<>();
        tutorialSlides.add(new TutorialSlide("What is G-code?", "G-code is a programming language that tells CNC machines exactly how to move and create your designs", R.drawable.ic_code));
        tutorialSlides.add(new TutorialSlide("How G-code is Created", "Upload images or designs, and our app converts them into precise G-code instructions", R.drawable.ic_image_to_code));
        tutorialSlides.add(new TutorialSlide("How CNC Machines Work", "CNC machines read G-code line by line to control motors and tools with precision", R.drawable.ic_cnc_machine));
        tutorialSlides.add(new TutorialSlide("Wireless Transmission", "Send G-code wirelessly via Bluetooth or USB directly to your CNC machine", R.drawable.ic_wireless_transmission));
        tutorialSlides.add(new TutorialSlide("App Features Overview", "- Scan or upload images\n- Generate G-code automatically\n- Preview in 2D and 3D\n- Wireless transmission", R.drawable.ic_features_overview));
    }

    private void completeTutorial() {
        Log.d(TAG, "Completing tutorial...");
        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        prefs.edit().putBoolean("tutorialCompleted", true).apply();
        
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
