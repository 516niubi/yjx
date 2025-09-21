package com.yjx.module;

import lombok.Data;

@Data
public class PartUpdateVTO {
    private Integer partId;
    private String partName;
    private String partDescription;
    private String partPrice;
    private String stockQuantity;
    private String supplierId;
}