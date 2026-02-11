package com.techmiraj.rentmanager.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.techmiraj.rentmanager.data.BillingType;

@Entity(tableName = "shops")
public class Shop {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    public String location;

    public long rentAmount;      // BDT
    public long securityAmount;  // BDT

    @NonNull
    public BillingType billingType = BillingType.MONTHLY;

    // for YEARLY billing; 1..12
    public int yearStartMonth = 1;

    public String photoPath;

    public boolean occupied;

    public long createdAt;
}
