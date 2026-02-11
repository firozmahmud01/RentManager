package com.techmiraj.rentmanager.data.model;

import androidx.room.Embedded;

import com.techmiraj.rentmanager.data.entity.Due;

public class DueWithPaid {
    @Embedded
    public Due due;
    public long paidAmount;
}
