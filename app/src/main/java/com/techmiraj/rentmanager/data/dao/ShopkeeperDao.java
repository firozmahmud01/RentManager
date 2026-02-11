package com.techmiraj.rentmanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.techmiraj.rentmanager.data.entity.Shopkeeper;
import com.techmiraj.rentmanager.data.model.ShopkeeperWithTotals;

import java.util.List;

@Dao
public interface ShopkeeperDao {

    @Query("SELECT s.*, " +
            "IFNULL((SELECT SUM(d.amount - IFNULL((SELECT SUM(pa.amount) FROM payment_allocations pa WHERE pa.dueId=d.id),0)) " +
                "FROM dues d WHERE d.shopkeeperId=s.id),0) AS dueTotal, " +
            "IFNULL((SELECT SUM(p.amount) FROM payments p WHERE p.shopkeeperId=s.id),0) AS paidTotal " +
            "FROM shopkeepers s ORDER BY s.name")
    LiveData<List<ShopkeeperWithTotals>> liveAllWithTotals();

    @Query("SELECT * FROM shopkeepers WHERE id=:id")
    LiveData<Shopkeeper> liveById(long id);

    @Query("SELECT * FROM shopkeepers ORDER BY name")
    List<Shopkeeper> allSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Shopkeeper s);

    @Update
    void update(Shopkeeper s);

    @Delete
    void delete(Shopkeeper s);
}
