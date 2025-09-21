package com.yjx.module;

import lombok.Data;

@Data
public class RepairAdd {
    private Integer userId;//当前登录用户id
    private Integer receptionistId;//接待员id
    private String phoneModel;//手机型号
    private String phoneIssueDescription;//手机问题描述
}
