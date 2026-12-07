package com.example.project;

import android.app.Application;
import android.widget.CheckBox;
import android.widget.LinearLayout;

public class MyApplication extends Application {
    private LinearLayout layout;
    private CheckBox checkBox;

    public LinearLayout getLayout() {
        return layout;
    }

    public void setLayout(LinearLayout layout) {
        this.layout = layout;
    }

    public CheckBox getCheckBox() {
        return checkBox;
    }

    public void setCheckBox(CheckBox checkBox) {
        this.checkBox = checkBox;
    }
}
