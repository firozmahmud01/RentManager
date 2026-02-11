package com.techmiraj.rentmanager.core;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.techmiraj.rentmanager.data.Converters;
import com.techmiraj.rentmanager.data.dao.AllocationDao;
import com.techmiraj.rentmanager.data.dao.AssignmentDao;
import com.techmiraj.rentmanager.data.dao.DueDao;
import com.techmiraj.rentmanager.data.dao.PaymentDao;
import com.techmiraj.rentmanager.data.dao.ShopDao;
import com.techmiraj.rentmanager.data.dao.ShopkeeperDao;
import com.techmiraj.rentmanager.data.entity.Assignment;
import com.techmiraj.rentmanager.data.entity.Due;
import com.techmiraj.rentmanager.data.entity.Payment;
import com.techmiraj.rentmanager.data.entity.PaymentAllocation;
import com.techmiraj.rentmanager.data.entity.Shop;
import com.techmiraj.rentmanager.data.entity.Shopkeeper;

@Database(
        entities = {Shop.class, Shopkeeper.class, Assignment.class, Due.class, Payment.class, PaymentAllocation.class},
        version = 1,
        exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract ShopDao shopDao();
    public abstract ShopkeeperDao shopkeeperDao();
    public abstract AssignmentDao assignmentDao();
    public abstract DueDao dueDao();
    public abstract PaymentDao paymentDao();
    public abstract AllocationDao allocationDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, BackupManager.DB_NAME).setJournalMode(JournalMode.TRUNCATE)
                            .build();
                }
            }
        }
        return instance;
    }

    public static void destroyInstance() {
        if (instance != null) {
            try { instance.close(); } catch (Exception ignore) {}
        }
        instance = null;
    }
}
