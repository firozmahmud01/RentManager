package com.techmiraj.rentmanager.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.techmiraj.rentmanager.data.BillingType;

@Entity(
        tableName = "dues",
        foreignKeys = {
                @ForeignKey(entity = Shopkeeper.class, parentColumns = "id", childColumns = "shopkeeperId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Shop.class, parentColumns = "id", childColumns = "shopId", onDelete = ForeignKey.SET_NULL)
        },
        indices = { @Index("shopkeeperId"), @Index("shopId") }
)
public class Due {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long shopkeeperId;
    public Long shopId; // nullable for general due

    @NonNull
    public BillingType periodType = BillingType.MONTHLY;

    public int year;  // for monthly: calendar year, for yearly: fiscal start year
    public int month; // 1..12 (for yearly: startMonth)

    public String title;

    public long amount;

    public long createdAt;
}
