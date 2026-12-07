package com.example.project;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.audiofx.Equalizer;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText editText1 = findViewById(R.id.editText1);
        EditText editText2 = findViewById(R.id.editText2);
        LinearLayout layout = findViewById(R.id.main);
        CheckBox checkBox = findViewById(R.id.checkBox);

        MyApplication application = (MyApplication) getApplication();
        application.setLayout(layout);
        application.setCheckBox(checkBox);

        PreferenceManager.setDefaultValues(this, R.xml.settings, false);
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);

        String id = preferences.getString("id", "");
        String pass = preferences.getString("password", "");
        boolean check = preferences.getBoolean("auto", false);
        String color = preferences.getString("color", "#FFFFFF");

       if (check) {
            editText1.setText(id);
            editText2.setText(pass);
        } else {
            editText1.setText("");
            editText2.setText("");
        }
         try {
             layout.setBackgroundColor(Color.parseColor(color));
         } catch (Exception e) {
             layout.setBackgroundColor(Color.WHITE);
         }


       checkBox.setChecked(check);
       checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
           @Override
           public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
               SharedPreferences.Editor editor  = preferences.edit();
               editor.putBoolean("auto", isChecked);
               editor.apply();
               if (isChecked) {
                   editText1.setText(preferences.getString("id", ""));
                   editText2.setText(preferences.getString("password", ""));
               } else {
                   editText1.setText("");
                   editText2.setText("");
               }
           }
       });

        Button button = findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = editText1.getText().toString();
                String pass = editText2.getText().toString();
                if (id.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(getBaseContext(), "입력해주세요", LENGTH_SHORT).show();
                } else {
                    if (id.equals(preferences.getString("id", "")) &&
                            pass.equals(preferences.getString("password", ""))) {
                        Intent intent = new Intent(getBaseContext(), LoginActivity.class);
                        intent.putExtra("id", id);
                        startActivity(intent);
                    } else {
                        Toast.makeText(getBaseContext(), "ID와 비밀번호를 확인해주세요", LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu1, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.item1) {
            intent = new Intent(Settings.ACTION_SETTINGS);
        } else {
            intent = new Intent(getBaseContext(), CustomSetting.class);
        }
        item.setChecked(true);
        startActivity(intent);
        return true;
    }
}
