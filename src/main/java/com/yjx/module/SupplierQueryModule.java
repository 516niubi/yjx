package com.yjx.module;

import lombok.Data;

@Data
public class SupplierQueryModule {

    private String searchKeyword;
    private Integer pageNum;
    private Integer pageSize;
    private String sortField;
    private String sortOrder;

}
