package com.yjx.module;



import lombok.Data;

@Data
public class PartAdd {

    private String partName;

    private Double partPrice;

    private Integer stockQuantity;

    private Integer supplierId;
}