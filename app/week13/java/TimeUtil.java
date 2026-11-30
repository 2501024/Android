package com.example.project;

import java.util.Locale;

public class TimeUtil {
    public static String convert(int millisecond) {
        int second = millisecond / 1000;
        int minute = second / 60;
        second %= 60;

        return String.format(Locale.KOREA, "%02d:%02d",
                minute, second);
    }
}
