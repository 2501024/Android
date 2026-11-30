package com.example.project;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class SoundPagerAdapter extends FragmentStateAdapter {
    SoundPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Fragment fragment = null;
        switch (position) {
            case 0:
                fragment = new SoundPoolFragment();
                break;
            case 1:
                fragment = new MediaPlayerFragment();
                break;
            case 2:
                fragment = new IntentFragment();
                break;
            case 3:
                fragment = new AudioTrackFragment();
        }
        return fragment;
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
