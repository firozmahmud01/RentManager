package com.techmiraj.rentmanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.techmiraj.rentmanager.data.BillingType;
import com.techmiraj.rentmanager.data.entity.Due;
import com.techmiraj.rentmanager.data.model.DueWithPaid;

import java.util.List;

@Dao
public interface DueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Due d);

    @Update
    void update(Due d);

    @Delete
    void delete(Due d);

    @Query("SELECT * FROM dues WHERE id=:id")
    LiveData<Due> liveById(long id);

    @Query("SELECT * FROM dues WHERE id=:id")
    Due byIdSync(long id);

    // Only show outstanding dues (remaining > 0)
    @Query("SELECT d.*, IFNULL((SELECT SUM(pa.amount) FROM payment_allocations pa WHERE pa.dueId=d.id),0) AS paidAmount " +
            "FROM dues d " +
            "WHERE d.shopkeeperId=:shopkeeperId AND d.amount > IFNULL((SELECT SUM(pa.amount) FROM payment_allocations pa WHERE pa.dueId=d.id),0) " +
            "ORDER BY d.year ASC, d.month ASC, d.createdAt ASC")
    LiveData<List<DueWithPaid>> liveDuesWithPaid(long shopkeeperId);

    @Query("SELECT d.*, IFNULL((SELECT SUM(pa.amount) FROM payment_allocations pa WHERE pa.dueId=d.id),0) AS paidAmount " +
            "FROM dues d WHERE d.shopkeeperId=:shopkeeperId " +
            "ORDER BY d.year ASC, d.month ASC, d.createdAt ASC")
    List<DueWithPaid> duesWithPaidSync(long shopkeeperId);

    @Query("SELECT MAX(year*100 + month) FROM dues WHERE shopkeeperId=:shopkeeperId AND shopId=:shopId AND periodType=:periodType")
    Integer maxYearMonth(long shopkeeperId, long shopId, BillingType periodType);

    @Query("SELECT MAX(year) FROM dues WHERE shopkeeperId=:shopkeeperId AND shopId=:shopId AND periodType=:periodType")
    Integer maxYear(long shopkeeperId, long shopId, BillingType periodType);

    @Query("SELECT SUM(amount) FROM dues WHERE shopkeeperId=:shopkeeperId")
    Long totalDue(long shopkeeperId);
}
