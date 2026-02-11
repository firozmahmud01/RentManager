package com.techmiraj.rentmanager.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "payment_allocations",
        foreignKeys = {
                @ForeignKey(entity = Payment.class, parentColumns = "id", childColumns = "paymentId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Due.class, parentColumns = "id", childColumns = "dueId", onDelete = ForeignKey.CASCADE)
        },
        indices = { @Index("paymentId"), @Index("dueId") }
)
public class PaymentAllocation {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long paymentId;
    public long dueId;

    public long amount;
}
