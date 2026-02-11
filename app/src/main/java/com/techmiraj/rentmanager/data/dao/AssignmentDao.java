package com.techmiraj.rentmanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.techmiraj.rentmanager.data.entity.Assignment;
import com.techmiraj.rentmanager.data.model.AssignedShopItem;

import java.util.List;

@Dao
public interface AssignmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Assignment a);

    @Query("SELECT * FROM assignments WHERE shopkeeperId=:shopkeeperId AND endDate IS NULL")
    List<Assignment> activeAssignmentsSync(long shopkeeperId);

    @Query("SELECT a.id as assignmentId, a.shopId as shopId, s.name as shopName, s.location as shopLocation, " +
            "a.securityPaidAmount as securityPaidAmount, a.securityReturned as securityReturned, " +
            "a.startDate as startDate, a.endDate as endDate " +
            "FROM assignments a JOIN shops s ON s.id=a.shopId " +
            "WHERE a.shopkeeperId=:shopkeeperId AND a.endDate IS NULL " +
            "ORDER BY a.startDate DESC")
    LiveData<List<AssignedShopItem>> liveActiveItems(long shopkeeperId);

    @Query("SELECT a.id as assignmentId, a.shopId as shopId, s.name as shopName, s.location as shopLocation, " +
            "a.securityPaidAmount as securityPaidAmount, a.securityReturned as securityReturned, " +
            "a.startDate as startDate, a.endDate as endDate " +
            "FROM assignments a JOIN shops s ON s.id=a.shopId " +
            "WHERE a.shopkeeperId=:shopkeeperId AND a.endDate IS NOT NULL " +
            "ORDER BY a.endDate DESC")
    LiveData<List<AssignedShopItem>> liveHistoryItems(long shopkeeperId);

    @Query("SELECT COUNT(*) FROM assignments WHERE shopId=:shopId AND endDate IS NULL")
    int activeCountForShop(long shopId);

    @Query("SELECT COUNT(*) FROM assignments WHERE shopkeeperId=:shopkeeperId AND endDate IS NULL")
    int activeCountForShopkeeper(long shopkeeperId);

    @Query("UPDATE assignments SET endDate=:endDate, securityReturned=:securityReturned WHERE id=:assignmentId")
    void endAssignment(long assignmentId, long endDate, boolean securityReturned);

    @Query("SELECT shopId FROM assignments WHERE id=:assignmentId")
    long shopIdForAssignment(long assignmentId);
}
