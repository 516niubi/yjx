package com.yjx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yjx.mapper.ManagementMapper;
import com.yjx.mapper.RepairMapper;
import com.yjx.mapper.UserMapper;
import com.yjx.module.ManagementAdd;
import com.yjx.module.ManagementUpdateVTO;
import com.yjx.pojo.Repair;
import com.yjx.pojo.RepairManagement;
import com.yjx.pojo.User;
import com.yjx.service.ManagementService;
import com.yjx.util.Md5Password;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ManagementServiceImpl extends ServiceImpl<ManagementMapper, RepairManagement> implements ManagementService {

    @Autowired
    private ManagementMapper managementMapper;

    @Autowired
    private RepairMapper repairMapper;

    @Autowired
    private UserMapper userMapper;
    @Override
    public Map<String, Object> getAllRepairManagementInfo(Integer userId, Integer userRole, String seacrchKeyword, Integer pageNum, Integer pageSize, String sortField, String sortOrder) {
        //权限查询如果用户userId不是1 3 4 则不能查询
        if (!(userRole == 1 || userRole == 3 || userRole == 4)){
            return null;
        }

        //处理分页参数 避免null或负数 设置默认值 页码默认1 每页默认10条
        int PageNum = pageNum == null ? 1 : pageNum;
        int PageSize = pageSize == null ? 10 : pageSize;

        Page<RepairManagement> page = new Page<>(PageNum, PageSize);

        //处理搜索关键纸 避免null导致SQL语法错误 null时设为空字符串
        String searchKeyword= seacrchKeyword == null ? "" : seacrchKeyword;
        //处理排列参数 默认按创建时间降序 避免null
        if (sortField == null || sortField.trim().isEmpty()){
            sortField = "created_at";
        }
        if (sortOrder == null || sortOrder.trim().isEmpty()){
            sortOrder = "desc";
        }

        IPage<RepairManagement> managementPage = managementMapper.getALLRepairManagementInfo(page, userId, searchKeyword, sortField, sortOrder);
        //封装响应格式
        Map<String, Object> result = new HashMap<>();
        result.put("repairManagement", managementPage.getRecords());
        result.put("count", managementPage.getTotal());
        return result;
    }

    @Override
    public Result<String> createRepairManagement(ManagementAdd managementAdd) {
        //ManagementAdd为接收前端传递的参数的模型 如果里面的订单id对象和维修备注为空则返回false不能创建
        //如果为空则返回 false
        if (managementAdd.getRepairNotes() == null || managementAdd.getRepairNotes().trim().isEmpty()){
            System.out.println("订单号或维修描述为空");
            return Result.fail("订单号或维修描述有误", 400);

        }

        //如过repairRequestId在数据库中存在也无法添加
        // 根据repairRequestId查询订单
        QueryWrapper<RepairManagement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("repair_request_id", managementAdd.getRepairRequestId());
        RepairManagement repairManagementx = this.getOne(queryWrapper);

        if (repairManagementx != null){
            System.out.println("维修管理订单已存在");
            return Result.fail("维修管理订单已存在", 400);
        }

        //通过repairRequestId查询repair_request表 如果查询不到则无法添加
        Repair repair = repairMapper.selectRepairById(managementAdd.getRepairRequestId());
        if (repair == null){
            System.out.println("维修订单不存在");
            return Result.fail("维修订单不存在", 400);
        }

        //如果信息填写正确 则添加
        RepairManagement repairManagement = new RepairManagement();
        repairManagement.setRepairRequestId(managementAdd.getRepairRequestId());
        repairManagement.setRepairNotes(managementAdd.getRepairNotes());
        repairManagement.setTechnicianId(managementAdd.getTechnicianId());
        repairManagement.setRepairPrice(-1.0);//默认价格设为-1.0表示还未设置价格
        repairManagement.setPaymentStatus("待支付");
        repairManagement.setUpdatedAt(LocalDateTime.now());
        repairManagement.setCreatedAt(LocalDateTime.now());


        boolean save = this.save(repairManagement);
        return save ? Result.success("创建成功", null) : Result.fail("创建失败", 500);
    }

    @Override
    public Result<String> deleteRepairManagement(Integer repairId, Integer userId, String password) {
        //校验参数 避免null导致异常
        if (repairId == null || userId == null || password == null || password.trim().isEmpty()) {
            return Result.fail("删除参数不能为空", 400);
        }
        //验证密码
        String intoPassword = Md5Password.generateMD5(password);

        //获取当前用户的密码
        User user = userMapper.selectById(userId);
//        if (user == null){
//            return Result.fail("当前用户不存在", 400);
//        }
        if (!intoPassword.equals(user.getUserPasswordHash())){
            return Result.fail("密码错误,删除失败", 400);
        }

        //检验订单是否完成支付 未完成支付则不能删除
        QueryWrapper<RepairManagement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("repair_id", repairId);
        RepairManagement repairManagement = this.getOne(queryWrapper);
        if (repairManagement == null){
            return Result.fail("订单不存在", 400);
        }
        if (!repairManagement.getPaymentStatus().equals("支付完成")){
            return Result.fail("订单未完成支付,请勿删除", 400);
        }

        int delete = managementMapper.deleteByRepairId(repairId);


        return delete > 0 ? Result.success("删除成功", null) : Result.fail("删除失败", 500);
    }

    @Override
    public Result<String> updateRepairManagement(ManagementUpdateVTO managementUpdateVTO) {

        //检验参数
        if (managementUpdateVTO.getRepairNotes().trim().isEmpty() ||
            managementUpdateVTO.getRepairPrice().trim().isEmpty() ||
            managementUpdateVTO.getTechnicianId() == null){
            return Result.fail("参数不能为空", 400);
        }
        double price = Double.parseDouble(managementUpdateVTO.getRepairPrice().trim());
        if (price < 0 ){
            return Result.fail("价格不能小于0", 400);
        }


        //如果修改的维修人id不是维修员 则无法修改
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", managementUpdateVTO.getTechnicianId());
        User user = userMapper.selectOne(queryWrapper);
        if (user == null || (!user.getRoleId().equals("1") && !user.getRoleId().equals("3") && !user.getRoleId().equals("4"))) {
            return Result.fail("维修人员不存在或角色权限不足", 400);
        }

        //更新数据
        //先得到原始数据
        RepairManagement repairManagement = this.getById(managementUpdateVTO.getRepairId());
        repairManagement.setRepairPrice(price);
        repairManagement.setRepairNotes(managementUpdateVTO.getRepairNotes());
        repairManagement.setTechnicianId(managementUpdateVTO.getTechnicianId());
        repairManagement.setPaymentStatus(managementUpdateVTO.getPaymentStatus());
        repairManagement.setUpdatedAt(LocalDateTime.now());

        boolean update = this.updateById(repairManagement);
        return update ? Result.success("更新成功", null) : Result.fail("更新失败", 500);
    }


}
