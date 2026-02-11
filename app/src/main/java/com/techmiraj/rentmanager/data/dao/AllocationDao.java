package com.techmiraj.rentmanager.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import com.techmiraj.rentmanager.data.entity.PaymentAllocation;

import java.util.List;

@Dao
public interface AllocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PaymentAllocation> allocations);
}
