package com.example.project;

import android.os.Bundle;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity1 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main1);

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        SoundPagerAdapter adapter =new SoundPagerAdapter(this);
        viewPager.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        TabLayoutMediator mediator = new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case 0 :
                        tab.setText("Sound Pool");
                        break;
                    case 1 :
                        tab.setText("Media Player");
                        break;
                    case 2 :
                        tab.setText("Intent");
                        break;
                    case 3 :
                        tab.setText("Audio Track");
                        break;
                }
            }
        });
        mediator.attach();
    }
}
