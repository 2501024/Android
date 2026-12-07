package com.example.project;

import android.graphics.Color;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CustomSetting extends PreferenceActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.settings);

        MyApplication application = (MyApplication) getApplication();
        ListPreference background = (ListPreference) findPreference("color");
        if (background != null) {
            background.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    String value = (String) newValue;
                    int index = background.findIndexOfValue(value);
                    application.getLayout().setBackgroundColor(Color.parseColor((String) background.getEntryValues()[index]));
                    return true;
                }
            });
        }

        CheckBoxPreference boxPreference = (CheckBoxPreference) findPreference("auto");
        if (boxPreference != null) {
            boxPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    application.getCheckBox().setChecked(boxPreference.isChecked());
                    return true;
                }
            });
        }

    }
}
