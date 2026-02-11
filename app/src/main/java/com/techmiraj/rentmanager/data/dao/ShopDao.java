package com.techmiraj.rentmanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.techmiraj.rentmanager.data.entity.Shop;

import java.util.List;

@Dao
public interface ShopDao {
    @Query("SELECT * FROM shops ORDER BY name")
    LiveData<List<Shop>> liveAll();

    @Query("SELECT * FROM shops ORDER BY name")
    List<Shop> allSync();

    @Query("SELECT * FROM shops WHERE id = :id")
    LiveData<Shop> liveById(long id);

    @Query("SELECT * FROM shops WHERE id = :id")
    Shop byIdSync(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Shop shop);

    @Update
    void update(Shop shop);

    @Delete
    void delete(Shop shop);

    @Query("UPDATE shops SET occupied = :occupied WHERE id = :shopId")
    void setOccupied(long shopId, boolean occupied);
}
