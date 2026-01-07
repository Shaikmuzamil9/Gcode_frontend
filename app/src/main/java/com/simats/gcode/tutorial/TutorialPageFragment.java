package com.simats.gcode.tutorial;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.res.ColorStateList;
import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.simats.gcode.R;

public class TutorialPageFragment extends Fragment {

    private static final String TAG = "STRICT_DEBUG_FRAG";
    private static final String ARG_POSITION = "position";
    private static final String ARG_TUTORIAL_SLIDE = "tutorial_slide";

    private TutorialSlide tutorialSlide;
    private int position;

    public static TutorialPageFragment newInstance(TutorialSlide slide, int position) {
        TutorialPageFragment fragment = new TutorialPageFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_TUTORIAL_SLIDE, slide);
        args.putInt(ARG_POSITION, position);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tutorialSlide = getArguments().getParcelable(ARG_TUTORIAL_SLIDE);
            position = getArguments().getInt(ARG_POSITION);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tutorial_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            ImageView imageView = view.findViewById(R.id.tutorial_image);
            View multiIconContainer = view.findViewById(R.id.multi_icon_container);
            View featuresListContainer = view.findViewById(R.id.features_list_container);
            TextView titleView = view.findViewById(R.id.tutorial_title);
            TextView descriptionView = view.findViewById(R.id.tutorial_description);

            if (tutorialSlide == null) {
                Log.e(TAG, "TutorialSlide is null for position " + position);
                return;
            }

            if (titleView != null) titleView.setText(tutorialSlide.getTitle());
            if (descriptionView != null) descriptionView.setText(tutorialSlide.getDescription());

            // Default visibilities
            if (imageView != null) imageView.setVisibility(View.VISIBLE);
            if (multiIconContainer != null) multiIconContainer.setVisibility(View.GONE);
            if (featuresListContainer != null) featuresListContainer.setVisibility(View.GONE);
            if (descriptionView != null) descriptionView.setVisibility(View.VISIBLE);

            int tintColor;
            if (position % 2 != 0) { // Positions 1, 3
                tintColor = ContextCompat.getColor(requireContext(), R.color.tutorial_green_btn);
            } else { // Positions 0, 2, 4
                tintColor = ContextCompat.getColor(requireContext(), R.color.tutorial_blue_btn);
            }

            if (position == 1) { // Slide 2: Multi Icon (File -> Code)
                if (imageView != null) imageView.setVisibility(View.GONE);
                if (multiIconContainer != null) multiIconContainer.setVisibility(View.VISIBLE);
                ImageView icon1 = view.findViewById(R.id.multi_icon_1);
                ImageView icon2 = view.findViewById(R.id.multi_icon_2);
                
                if (icon1 != null) {
                    icon1.setImageResource(R.drawable.ic_file);
                    icon1.setImageTintList(ColorStateList.valueOf(tintColor));
                }
                if (icon2 != null) {
                    icon2.setImageResource(R.drawable.ic_code);
                    icon2.setImageTintList(ColorStateList.valueOf(tintColor));
                }
            } else if (position == 3) { // Slide 4: Multi Icon (Phone -> Wireless -> Chip)
                if (imageView != null) imageView.setVisibility(View.GONE);
                if (multiIconContainer != null) multiIconContainer.setVisibility(View.VISIBLE);
                ImageView icon1 = view.findViewById(R.id.multi_icon_1);
                ImageView icon2 = view.findViewById(R.id.multi_icon_2);
                ImageView arrow = view.findViewById(R.id.multi_icon_arrow);
                
                if (icon1 != null) {
                    icon1.setImageResource(R.drawable.ic_baseline_phone_android_24);
                    icon1.setImageTintList(ColorStateList.valueOf(tintColor));
                }
                if (icon2 != null) {
                    icon2.setImageResource(R.drawable.ic_code);
                    icon2.setImageTintList(ColorStateList.valueOf(tintColor));
                }
                if (arrow != null) {
                    arrow.setImageResource(R.drawable.ic_baseline_wifi_24);
                    arrow.setImageTintList(ColorStateList.valueOf(tintColor));
                }
            } else if (position == 4) { // Slide 5: Single Icon + List
                if (imageView != null) {
                    imageView.setImageResource(R.drawable.ic_check_circle);
                    imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.tutorial_green_btn)));
                }
                if (featuresListContainer != null) featuresListContainer.setVisibility(View.VISIBLE);
                if (descriptionView != null) descriptionView.setVisibility(View.GONE);
            } else {
                if (imageView != null) {
                    imageView.setImageResource(tutorialSlide.getImage());
                    imageView.setImageTintList(ColorStateList.valueOf(tintColor));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onViewCreated for position " + position, e);
        }
    }
}
