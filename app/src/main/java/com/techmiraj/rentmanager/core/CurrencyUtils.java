package com.techmiraj.rentmanager.core;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtils {
    private static final NumberFormat NF = NumberFormat.getInstance(Locale.US);

    public static String bdt(long amount) {
        return "৳" + NF.format(amount);
    }
}
