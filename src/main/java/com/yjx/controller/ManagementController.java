package com.yjx.controller;

import com.yjx.module.ManagementAdd;
import com.yjx.module.ManagementUpdateVTO;
import com.yjx.module.RepairQueryModule;
import com.yjx.service.ManagementService;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/management")
public class ManagementController {

    @Autowired
    private ManagementService managementService;

    @GetMapping("/getAllRepairManagement")
    public Result<Map<String, Object>> getAllRepairManagementInfo(
            @RequestParam("userId") Integer userId,
            @RequestParam("userRole") Integer userRole,
            @RequestParam(value = "searchKeyword", required = false) String seacrchKeyword,
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "sortField", required = false) String sortField,
            @RequestParam(value = "sortOrder", required = false) String sortOrder){

        Map<String, Object> data =managementService.getAllRepairManagementInfo(userId, userRole, seacrchKeyword, pageNum, pageSize, sortField, sortOrder);
        return Result.success(data);
    }

    @PostMapping("/createRepairManagement")
    public Result<String> createRepairManagement(@RequestBody ManagementAdd managementAdd){
        return managementService.createRepairManagement(managementAdd);
    }

    @PostMapping("/deleteRepairManagement")
    public Result<String> deleteRepairManagement(@RequestParam("repairId") Integer repairId,
                                                 @RequestParam("userId") Integer userId,
                                                 @RequestParam("userPasswd") String userPasswd){
        return managementService.deleteRepairManagement(repairId, userId, userPasswd);
    }

    @PostMapping("/updateRepairManagement")
    public Result<String> updateRepairManagement(@RequestBody ManagementUpdateVTO managementUpdateVTO){
        return managementService.updateRepairManagement(managementUpdateVTO);
    }


}
