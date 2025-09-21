package com.yjx.module;

import lombok.Data;

@Data
public class ManagementAdd {
    private Integer repairRequestId;//报修单id
    private Integer technicianId;//维修员id
    private String repairNotes;//维修备注
}
