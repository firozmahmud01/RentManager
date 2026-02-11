package com.techmiraj.rentmanager.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "assignments",
        foreignKeys = {
                @ForeignKey(entity = Shop.class, parentColumns = "id", childColumns = "shopId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Shopkeeper.class, parentColumns = "id", childColumns = "shopkeeperId", onDelete = ForeignKey.CASCADE)
        },
        indices = { @Index("shopId"), @Index("shopkeeperId") }
)
public class Assignment {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long shopId;
    public long shopkeeperId;

    public long startDate; // epoch ms
    public Long endDate;   // nullable

    public long securityPaidAmount;
    public boolean securityReturned;

    public long createdAt;
}
