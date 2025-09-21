package com.yjx.module;

import lombok.Data;

@Data
public class SupplierUpdate {
    private Integer supplierManagementId;
    private Integer supplierId;
    private Integer partId;
    private Integer supplyQuantity;
}