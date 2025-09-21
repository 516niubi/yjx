package com.yjx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yjx.module.ManagementAdd;
import com.yjx.module.ManagementUpdateVTO;
import com.yjx.pojo.RepairManagement;
import com.yjx.util.Result;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

public interface ManagementService extends IService<RepairManagement> {

    Map<String, Object> getAllRepairManagementInfo(Integer userId, Integer userRole, String seacrchKeyword, Integer pageNum, Integer pageSize, String sortField, String sortOrder);

    Result<String> createRepairManagement(ManagementAdd managementAdd);

    Result<String> deleteRepairManagement(Integer repairId,Integer userId, String password);

    Result<String> updateRepairManagement(ManagementUpdateVTO managementUpdateVTO);
}
