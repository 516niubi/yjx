package com.yjx.module;

import lombok.Data;

@Data
public class ManagementUpdateVTO {

    private Integer repairId;
    private String repairPrice;
    private String paymentStatus;
    private String repairNotes;
    private Integer technicianId;
}
