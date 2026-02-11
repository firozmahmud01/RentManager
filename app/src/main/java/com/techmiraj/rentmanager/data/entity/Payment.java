package com.techmiraj.rentmanager.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "payments",
        foreignKeys = {
                @ForeignKey(entity = Shopkeeper.class, parentColumns = "id", childColumns = "shopkeeperId", onDelete = ForeignKey.CASCADE)
        },
        indices = { @Index("shopkeeperId") }
)
public class Payment {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long shopkeeperId;

    public String title;
    public long amount;

    public long createdAt;
}
