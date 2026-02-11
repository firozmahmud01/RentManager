package com.techmiraj.rentmanager.data.model;

import androidx.room.Embedded;

import com.techmiraj.rentmanager.data.entity.Shopkeeper;

public class ShopkeeperWithTotals {
    @Embedded
    public Shopkeeper shopkeeper;

    public long dueTotal;
    public long paidTotal;
}
