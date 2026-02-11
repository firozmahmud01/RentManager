package com.techmiraj.rentmanager.data;

import androidx.room.TypeConverter;

public class Converters {
    @TypeConverter
    public static String fromBilling(BillingType t) {
        return t == null ? null : t.name();
    }

    @TypeConverter
    public static BillingType toBilling(String s) {
        return s == null ? null : BillingType.valueOf(s);
    }
}
