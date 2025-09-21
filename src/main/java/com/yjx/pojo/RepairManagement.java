package com.yjx.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data  // 自动生成getter和setter方法
@TableName(value = "yjx_repair_management")  // 指定数据库表名
@Builder  // 构造器
@AllArgsConstructor  // 全参构造函数
@NoArgsConstructor  // 无参构造函数
public class RepairManagement {
    @TableId(type = IdType.AUTO)
    private Integer repairId;

    private Integer repairRequestId; // 报修单id
    private Integer technicianId; // 维修工id
    private Double repairPrice; // 维修价格
    private String paymentStatus;
    private String repairNotes; // 维修备注
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String phoneModel;
    @TableField(exist = false)
    private String statusName;//维修单状态名称
}
