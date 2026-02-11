package com.techmiraj.rentmanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.techmiraj.rentmanager.data.entity.Payment;

import java.util.List;

@Dao
public interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Payment p);

    @Update
    void update(Payment p);

    @Delete
    void delete(Payment p);

    @Query("SELECT * FROM payments WHERE id=:id")
    LiveData<Payment> liveById(long id);

    @Query("SELECT * FROM payments WHERE id=:id")
    Payment byIdSync(long id);

    @Query("SELECT * FROM payments WHERE shopkeeperId=:shopkeeperId ORDER BY createdAt DESC")
    LiveData<List<Payment>> livePayments(long shopkeeperId);

    @Query("SELECT SUM(amount) FROM payments WHERE shopkeeperId=:shopkeeperId")
    Long totalPayments(long shopkeeperId);
}
