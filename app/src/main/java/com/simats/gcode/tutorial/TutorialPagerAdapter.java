package com.simats.gcode.tutorial;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;
import com.simats.gcode.R;

public class TutorialPagerAdapter extends FragmentStateAdapter {

    private final List<TutorialSlide> tutorialSlides;

    public TutorialPagerAdapter(@NonNull FragmentActivity fragmentActivity, List<TutorialSlide> tutorialSlides) {
        super(fragmentActivity);
        this.tutorialSlides = tutorialSlides;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return TutorialPageFragment.newInstance(tutorialSlides.get(position), position);
    }

    @Override
    public int getItemCount() {
        return tutorialSlides.size();
    }
}