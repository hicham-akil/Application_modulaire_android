package com.example.projectstudy.core.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class StudyDates {

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    private StudyDates() {
    }

    public static String todayKey() {
        SimpleDateFormat sdf = newFormat();
        return sdf.format(Calendar.getInstance().getTime());
    }

    public static boolean isValidKey(String dateKey) {
        return parseToCalendar(dateKey) != null;
    }

    public static String weekStartKey(String dateKey, Locale locale) {
        Calendar parsed = parseToCalendar(dateKey);
        if (parsed == null) {
            return null;
        }
        Locale effectiveLocale = locale != null ? locale : Locale.getDefault();
        Calendar cal = Calendar.getInstance(effectiveLocale);
        cal.clear();
        cal.set(parsed.get(Calendar.YEAR), parsed.get(Calendar.MONTH), parsed.get(Calendar.DAY_OF_MONTH), 12, 0, 0);
        int firstDay = cal.getFirstDayOfWeek();
        int currentDay = cal.get(Calendar.DAY_OF_WEEK);
        int diff = (currentDay - firstDay + 7) % 7;
        cal.add(Calendar.DAY_OF_MONTH, -diff);
        return newFormat().format(cal.getTime());
    }

    public static String monthStartKey(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12: " + month);
        }
        return String.format(Locale.US, "%04d-%02d-01", year, month);
    }

    public static int daysInMonth(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12: " + month);
        }
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.clear();
        cal.set(year, month - 1, 1, 12, 0, 0);
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static String addDays(String dateKey, int n) {
        Calendar cal = parseToCalendar(dateKey);
        if (cal == null) {
            return null;
        }
        cal.add(Calendar.DAY_OF_MONTH, n);
        return newFormat().format(cal.getTime());
    }

    public static boolean isFuture(String dateKey) {
        if (!isValidKey(dateKey)) {
            return false;
        }
        return dateKey.compareTo(todayKey()) > 0;
    }

    public static int getYear(String dateKey) {
        Calendar cal = parseToCalendar(dateKey);
        if (cal == null) {
            return Calendar.getInstance().get(Calendar.YEAR);
        }
        return cal.get(Calendar.YEAR);
    }

    public static int getMonth(String dateKey) {
        Calendar cal = parseToCalendar(dateKey);
        if (cal == null) {
            return Calendar.getInstance().get(Calendar.MONTH) + 1;
        }
        return cal.get(Calendar.MONTH) + 1;
    }

    public static int getDayOfMonth(String dateKey) {
        Calendar cal = parseToCalendar(dateKey);
        if (cal == null) {
            return 1;
        }
        return cal.get(Calendar.DAY_OF_MONTH);
    }

    public static Date toDate(String dateKey) {
        Calendar cal = parseToCalendar(dateKey);
        return cal != null ? cal.getTime() : null;
    }

    public static Calendar toCalendar(String dateKey) {
        return parseToCalendar(dateKey);
    }

    private static SimpleDateFormat newFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        sdf.setLenient(false);
        return sdf;
    }

    private static Calendar parseToCalendar(String dateKey) {
        if (dateKey == null || dateKey.length() != 10) {
            return null;
        }
        if (dateKey.charAt(4) != '-' || dateKey.charAt(7) != '-') {
            return null;
        }
        for (int i = 0; i < 10; i++) {
            if (i == 4 || i == 7) continue;
            char c = dateKey.charAt(i);
            if (c < '0' || c > '9') {
                return null;
            }
        }
        try {
            Date date = newFormat().parse(dateKey);
            if (date == null) {
                return null;
            }
            Calendar cal = Calendar.getInstance(Locale.US);
            cal.setTime(date);
            cal.set(Calendar.HOUR_OF_DAY, 12);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal;
        } catch (ParseException e) {
            return null;
        }
    }
}
