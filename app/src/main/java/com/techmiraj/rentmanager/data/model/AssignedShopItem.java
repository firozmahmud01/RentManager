package com.techmiraj.rentmanager.data.model;

import com.techmiraj.rentmanager.data.entity.Assignment;

public class AssignedShopItem {
    public long assignmentId;
    public long shopId;
    public String shopName;
    public String shopLocation;

    public long securityPaidAmount;
    public boolean securityReturned;

    public long startDate;
    public Long endDate;
}
