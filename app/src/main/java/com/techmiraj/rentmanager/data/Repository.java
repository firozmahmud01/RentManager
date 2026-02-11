package com.techmiraj.rentmanager.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.techmiraj.rentmanager.core.AppDatabase;
import com.techmiraj.rentmanager.core.AppExecutors;
import com.techmiraj.rentmanager.core.DateUtils;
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
import com.techmiraj.rentmanager.data.model.AssignedShopItem;
import com.techmiraj.rentmanager.data.model.DueWithPaid;
import com.techmiraj.rentmanager.data.model.ShopkeeperWithTotals;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Repository {

    private final Context appContext;
    private final AppDatabase db;

    private final ShopDao shopDao;
    private final ShopkeeperDao shopkeeperDao;
    private final AssignmentDao assignmentDao;
    private final DueDao dueDao;
    private final PaymentDao paymentDao;
    private final AllocationDao allocationDao;

    public Repository(Context context) {
        appContext = context.getApplicationContext();
        db = AppDatabase.getInstance(appContext);
        shopDao = db.shopDao();
        shopkeeperDao = db.shopkeeperDao();
        assignmentDao = db.assignmentDao();
        dueDao = db.dueDao();
        paymentDao = db.paymentDao();
        allocationDao = db.allocationDao();
    }

    // ----- Shops -----
    public LiveData<List<Shop>> liveShops() { return shopDao.liveAll(); }
    public LiveData<Shop> liveShop(long id) { return shopDao.liveById(id); }

    public void saveShop(Shop shop, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            if (shop.id == 0) shopDao.insert(shop);
            else shopDao.update(shop);
            if (onDone != null) onDone.run();
        });
    }

    public void deleteShopIfSafe(Shop shop, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            int active = assignmentDao.activeCountForShop(shop.id);
            if (active > 0) {
                if (cb != null) cb.onResult(false, "Shop is occupied. Release first.");
                return;
            }
            shopDao.delete(shop);
            if (cb != null) cb.onResult(true, "Shop deleted");
        });
    }

    // ----- Shopkeepers -----
    public LiveData<List<ShopkeeperWithTotals>> liveShopkeepersWithTotals() { return shopkeeperDao.liveAllWithTotals(); }
    public LiveData<Shopkeeper> liveShopkeeper(long id) { return shopkeeperDao.liveById(id); }

    public void saveShopkeeper(Shopkeeper s, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            if (s.id == 0) shopkeeperDao.insert(s);
            else shopkeeperDao.update(s);
            if (onDone != null) onDone.run();
        });
    }

    public void deleteShopkeeperIfSafe(Shopkeeper s, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            int active = assignmentDao.activeCountForShopkeeper(s.id);
            if (active > 0) {
                if (cb != null) cb.onResult(false, "Shopkeeper has active shop(s). Release first.");
                return;
            }
            shopkeeperDao.delete(s);
            if (cb != null) cb.onResult(true, "Shopkeeper deleted");
        });
    }

    // ----- Assignments -----
    public LiveData<List<AssignedShopItem>> liveActiveAssigned(long shopkeeperId) {
        return assignmentDao.liveActiveItems(shopkeeperId);
    }

    public LiveData<List<AssignedShopItem>> liveHistoryAssigned(long shopkeeperId) {
        return assignmentDao.liveHistoryItems(shopkeeperId);
    }

    public void assignShops(long shopkeeperId, List<Long> shopIds, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            long now = DateUtils.now();
            for (Long shopId : shopIds) {
                if (shopId == null) continue;
                Shop shop = shopDao.byIdSync(shopId);
                if (shop == null || shop.occupied) continue;

                Assignment a = new Assignment();
                a.shopId = shopId;
                a.shopkeeperId = shopkeeperId;
                a.startDate = now;
                a.endDate = null;
                a.securityPaidAmount = shop.securityAmount;
                a.securityReturned = false;
                a.createdAt = now;
                assignmentDao.insert(a);

                shopDao.setOccupied(shopId, true);
            }
            ensureAutoDuesForShopkeeper(shopkeeperId);
            if (onDone != null) onDone.run();
        });
    }

    public void releaseAssignment(long assignmentId, boolean securityReturned, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            long shopId = assignmentDao.shopIdForAssignment(assignmentId);
            assignmentDao.endAssignment(assignmentId, DateUtils.now(), securityReturned);
            shopDao.setOccupied(shopId, false);
            if (onDone != null) onDone.run();
        });
    }

    // ----- Ledger -----
    public LiveData<List<DueWithPaid>> liveDues(long shopkeeperId) {
        return dueDao.liveDuesWithPaid(shopkeeperId);
    }

    public LiveData<List<Payment>> livePayments(long shopkeeperId) {
        return paymentDao.livePayments(shopkeeperId);
    }

    public LiveData<Due> liveDue(long dueId) { return dueDao.liveById(dueId); }
    public LiveData<Payment> livePayment(long paymentId) { return paymentDao.liveById(paymentId); }

    public void addManualDue(long shopkeeperId, Long shopId, BillingType type, int year, int month, String title, long amount, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            Due d = new Due();
            d.shopkeeperId = shopkeeperId;
            d.shopId = shopId;
            d.periodType = type;
            d.year = year;
            d.month = month;
            d.title = title;
            d.amount = amount;
            d.createdAt = DateUtils.now();
            dueDao.insert(d);
            if (onDone != null) onDone.run();
        });
    }

    public void updateDue(Due due, Runnable onDone) {
        AppExecutors.get().io().execute(() -> {
            dueDao.update(due);
            if (onDone != null) onDone.run();
        });
    }

    public void deleteDue(long dueId, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            Due d = dueDao.byIdSync(dueId);
            if (d == null) {
                if (cb != null) cb.onResult(false, "Due not found");
                return;
            }
            dueDao.delete(d);
            if (cb != null) cb.onResult(true, "Due deleted");
        });
    }

    public void addPaymentOldestFirst(long shopkeeperId, String title, long amount, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            if (amount <= 0) {
                if (cb != null) cb.onResult(false, "Amount must be > 0");
                return;
            }

            Payment p = new Payment();
            p.shopkeeperId = shopkeeperId;
            p.title = title;
            p.amount = amount;
            p.createdAt = DateUtils.now();
            long paymentId = paymentDao.insert(p);

            allocatePaymentOldestFirst(shopkeeperId, paymentId, amount);

            if (cb != null) cb.onResult(true, "Payment saved");
        });
    }

    public void deletePayment(long paymentId, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            Payment p = paymentDao.byIdSync(paymentId);
            if (p == null) {
                if (cb != null) cb.onResult(false, "Payment not found");
                return;
            }
            paymentDao.delete(p); // allocations cascade
            if (cb != null) cb.onResult(true, "Payment deleted");
        });
    }

    // Simplest: editing payment = delete old (allocations cascade) then create new payment & re-allocate
    public void editPaymentReallocate(long paymentId, long shopkeeperId, String title, long amount, ResultCallback cb) {
        AppExecutors.get().io().execute(() -> {
            Payment old = paymentDao.byIdSync(paymentId);
            if (old != null) paymentDao.delete(old);

            if (amount <= 0) {
                if (cb != null) cb.onResult(false, "Amount must be > 0");
                return;
            }

            Payment p = new Payment();
            p.shopkeeperId = shopkeeperId;
            p.title = title;
            p.amount = amount;
            p.createdAt = DateUtils.now();
            long newId = paymentDao.insert(p);
            allocatePaymentOldestFirst(shopkeeperId, newId, amount);

            if (cb != null) cb.onResult(true, "Payment updated");
        });
    }

    private void allocatePaymentOldestFirst(long shopkeeperId, long paymentId, long amount) {
        List<DueWithPaid> dues = dueDao.duesWithPaidSync(shopkeeperId);
        // oldest first by (year, month, createdAt)
        Collections.sort(dues, Comparator.comparingInt((DueWithPaid d) -> d.due.year)
                .thenComparingInt(d -> d.due.month)
                .thenComparingLong(d -> d.due.createdAt));

        long remainingPayment = amount;
        List<PaymentAllocation> allocs = new ArrayList<>();
        for (DueWithPaid dwp : dues) {
            if (remainingPayment <= 0) break;
            long remainingDue = Math.max(0, dwp.due.amount - dwp.paidAmount);
            if (remainingDue <= 0) continue;

            long alloc = Math.min(remainingDue, remainingPayment);
            remainingPayment -= alloc;

            PaymentAllocation pa = new PaymentAllocation();
            pa.paymentId = paymentId;
            pa.dueId = dwp.due.id;
            pa.amount = alloc;
            allocs.add(pa);

            dwp.paidAmount += alloc;
        }
        if (!allocs.isEmpty()) allocationDao.insertAll(allocs);
        // Any leftover payment is kept as "unallocated credit" in the payment record itself.
    }

    // ----- Auto due generation -----
    public void ensureAutoDuesForAllShopkeepers() {
        AppExecutors.get().io().execute(() -> {
            List<Shopkeeper> all = shopkeeperDao.allSync();
            for (Shopkeeper sk : all) {
                ensureAutoDuesForShopkeeper(sk.id);
            }
        });
    }

    public void ensureAutoDuesForShopkeeper(long shopkeeperId) {
        List<Assignment> active = assignmentDao.activeAssignmentsSync(shopkeeperId);
        if (active == null || active.isEmpty()) return;

        int cy = DateUtils.currentYear();
        int cm = DateUtils.currentMonth1to12();

        for (Assignment a : active) {
            Shop shop = shopDao.byIdSync(a.shopId);
            if (shop == null) continue;

            if (shop.billingType == BillingType.MONTHLY) {
                Integer max = dueDao.maxYearMonth(shopkeeperId, shop.id, BillingType.MONTHLY);

                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(a.startDate);
                int startY = cal.get(Calendar.YEAR);
                int startM = cal.get(Calendar.MONTH) + 1;

                int y, m;
                if (max == null) {
                    y = startY;
                    m = startM - 1;
                } else {
                    y = max / 100;
                    m = max % 100;
                }

                while (true) {
                    // next month
                    m += 1;
                    if (m == 13) { m = 1; y += 1; }
                    if (y > cy || (y == cy && m > cm)) break;

                    Due d = new Due();
                    d.shopkeeperId = shopkeeperId;
                    d.shopId = shop.id;
                    d.periodType = BillingType.MONTHLY;
                    d.year = y;
                    d.month = m;
                    d.amount = shop.rentAmount;
                    d.title = "Rent - " + shop.name + " (" + y + "-" + String.format("%02d", m) + ")";
                    d.createdAt = DateUtils.now();
                    dueDao.insert(d);
                }

            } else { // YEARLY
                int startMonth = Math.max(1, Math.min(12, shop.yearStartMonth));
                int fiscalYear = (cm >= startMonth) ? cy : (cy - 1);

                Integer maxY = dueDao.maxYear(shopkeeperId, shop.id, BillingType.YEARLY);
                int lastFiscal = (maxY == null) ? (fiscalYear - 1) : maxY;

                for (int fy = lastFiscal + 1; fy <= fiscalYear; fy++) {
                    Due d = new Due();
                    d.shopkeeperId = shopkeeperId;
                    d.shopId = shop.id;
                    d.periodType = BillingType.YEARLY;
                    d.year = fy;
                    d.month = startMonth;
                    d.amount = shop.rentAmount;
                    d.title = "Yearly Rent - " + shop.name + " (FY" + fy + "-" + (fy + 1) + ")";
                    d.createdAt = DateUtils.now();
                    dueDao.insert(d);
                }
            }
        }
    }

    // ----- callbacks -----
    public interface ResultCallback {
        void onResult(boolean ok, String message);
    }
}
