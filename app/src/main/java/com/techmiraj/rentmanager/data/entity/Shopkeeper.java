package com.techmiraj.rentmanager.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "shopkeepers")
public class Shopkeeper {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    public String phone;
    public String address;

    public String facePath;
    public String voterFrontPath;
    public String voterBackPath;

    public long createdAt;
}
