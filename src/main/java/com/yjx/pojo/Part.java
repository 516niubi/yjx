package com.yjx.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@TableName("yjx_parts")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Part {
    @TableId(type = IdType.AUTO)
    private Integer partId;
    private String partName;
    private String partDescription;
    private Double partPrice;
    private Integer stockQuantity;
    private Integer supplierId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}