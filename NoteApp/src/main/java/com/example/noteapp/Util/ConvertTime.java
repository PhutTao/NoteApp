package com.example.noteapp.Util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ConvertTime {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss";

    public static String parseString(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat(PATTERN, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    public static Calendar parseCalendar(String time) {
        SimpleDateFormat sdf = new SimpleDateFormat(PATTERN, Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        try {
            Date date = sdf.parse(time);
            if (date != null) calendar.setTime(date);
        } catch (ParseException e) {
            // bỏ qua, trả về thời gian hiện tại
        }
        return calendar;
    }
}
