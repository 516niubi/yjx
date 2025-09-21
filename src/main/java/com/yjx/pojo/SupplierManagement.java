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
@TableName(value = "yjx_supplier_management")  // 指定数据库表名
@Builder  // 构造器
@AllArgsConstructor  // 全参构造函数
@NoArgsConstructor  // 无参构造函数
public class SupplierManagement {
    @TableId(type = IdType.AUTO)
    private Integer supplierManagementId;

    private Integer supplierId;//供应商id
    private Integer partId;//配件id
    private Integer supplyQuantity;//供货数量
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String supplierName;//供应商名称
    @TableField(exist = false)
    private String partName;//配件名称

}
