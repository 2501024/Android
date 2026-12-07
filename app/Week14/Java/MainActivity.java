package com.example.project;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private LinearLayout layout;
    private SharedPreferences preferences;
    static final String FILENAME = "TestUserID";
    private SharedPreferences.Editor editor;
    private CheckBox checkBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layout = findViewById(R.id.main);

        EditText editText1 = findViewById(R.id.editText1);
        EditText editText2 = findViewById(R.id.editText2);

        preferences = getSharedPreferences(FILENAME, MODE_PRIVATE);
        editor = preferences.edit();

        if (!preferences.contains("color") && !preferences.contains("id")) {
            editor.putString("id", "");
            editor.putString("password", "");
            editor.putString("color", "#FFFFFF");
            editor.putBoolean("auto", false);
            editor.apply();
        }

        String id = preferences.getString("id", "");
        String pass = preferences.getString("password", "");
        boolean check = preferences.getBoolean("auto", false);
        String color = preferences.getString("color", "#FFFFFF");

        if (id.isEmpty()) {
            preferenceDialog();
        } else if (check) {
            editText1.setText(id);
            editText2.setText(pass);
        } else {
            editText1.setText("");
            editText2.setText("");
        }

        layout.setBackgroundColor(Color.parseColor(color));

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

        checkBox = findViewById(R.id.checkBox);
        checkBox.setChecked(check);
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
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
    }

    private void preferenceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("비밀 번호 설정");
        View view = View.inflate(this, R.layout.dialog, null);
        builder.setView(view);

        EditText editText1 = view.findViewById(R.id.editText1);
        EditText editText2 = view.findViewById(R.id.editText2);
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String id = editText1.getText().toString();
                String pass = editText2.getText().toString();
                if (id.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(getBaseContext(), "입력해주세요", LENGTH_SHORT).show();
                } else {
                    editor.putString("id", id);
                    editor.putString("password", pass);
                    editor.apply();
                    Toast.makeText(getBaseContext(), "Preference에 저장 되었음", LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Toast.makeText(getBaseContext(), "취소", LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item1) {
            preferenceDialog();
            checkBox.setChecked(false);
        } else {
            colorDialog();
        }
        item.setChecked(true);
        return true;
    }

    private void colorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("배경색 선정");
        builder.setSingleChoiceItems(R.array.color, 3, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String[] value = getResources().getStringArray(R.array.color_values);
                layout.setBackgroundColor(Color.parseColor(value[which]));
                editor.putString("color", value[which]);
                editor.apply();
            }
        });
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Toast.makeText(getBaseContext(), "배경색 저장", LENGTH_SHORT).show();
            }
        });
        builder.show();
    }
}
