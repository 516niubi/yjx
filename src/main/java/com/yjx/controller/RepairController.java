package com.yjx.controller;

import com.yjx.module.ReceptionistVO;
import com.yjx.module.RepairAdd;
import com.yjx.module.RepairQueryModule;
import com.yjx.service.RepairService;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/repair")
public class RepairController {

    @Autowired
    private RepairService repairService;

    //@ModelAttribute是告诉SpringMVC，将前端传递的参数封装成RepairQueryModule对象
    @GetMapping("/getAllRepair")
    public Result<Map<String, Object>> getAllRepair(@ModelAttribute RepairQueryModule repairQueryModule){
        return repairService.getRepairListByCondition(repairQueryModule);
    }

    @GetMapping("/getAllReceptionist")
    public Result<List<ReceptionistVO>> getAllReceptionist(){
        List<ReceptionistVO> receptionist = repairService.getAllReceptionist();
        return Result.success(receptionist);
    }

    /**
     * 删除报修单
     * @param repairId 报修单id
     * @param userId 用户id
     * @param password 用户密码
     * @return
     */

    @PostMapping("/deleteRepair")
    public Result<String> deleteRepair(@RequestParam Integer repairId,@RequestParam Integer userId, @RequestParam String password){
        boolean delete = repairService.deleteRepair(repairId, userId, password);
        if (delete){
            return Result.success("删除成功");
        }
        return Result.fail("订单不存在或删除权限", 403);
    }

    @PostMapping("/createRepair")
    public Result<String> createRepair(@RequestBody RepairAdd repairAdd){
        boolean save = repairService.createRepair(repairAdd);
        return save ? Result.success("维修订单创建成功") : Result.fail("维修订单创建失败", 500);
    }
}
