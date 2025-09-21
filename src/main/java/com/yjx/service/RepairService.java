package com.yjx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yjx.module.ReceptionistVO;
import com.yjx.module.RepairAdd;
import com.yjx.module.RepairQueryModule;
import com.yjx.pojo.Repair;
import com.yjx.util.Result;

import java.util.List;
import java.util.Map;

public interface RepairService  extends IService<Repair> {

    List<ReceptionistVO> getAllReceptionist();

    Result<Map<String, Object>> getRepairListByCondition(RepairQueryModule repairQueryModule);

    boolean deleteRepair(Integer repairId,Integer userId, String password);

    Boolean createRepair(RepairAdd repairAdd);
}
