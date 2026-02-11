package com.techmiraj.rentmanager.core;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final SimpleDateFormat DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    public static String formatDate(long epochMillis) {
        return DATE.format(new Date(epochMillis));
    }

    public static int currentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    public static int currentMonth1to12() {
        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }

    public static long now() {
        return System.currentTimeMillis();
    }
}
