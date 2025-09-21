package com.yjx.module;

import lombok.Data;

@Data
public class RepairQueryModule {

    private Integer userId;// 用户id
    private Integer userRole;
    private String searchKeyword;// 搜索关键字 用于模糊查询
    private Integer pageNum = 1;// 当前页码 默认1(防止前端未传)
    private Integer pageSize = 10;// 每页显示的记录数  默认10
    private String sortField;// 排序字段
    private String sortOrder;// 排序方式(asc/desc)

}
