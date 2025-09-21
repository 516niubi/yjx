package com.yjx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yjx.mapper.PartMapper;
import com.yjx.mapper.SupplierMapper;
import com.yjx.mapper.UserMapper;
import com.yjx.module.SupplierAdd;
import com.yjx.module.SupplierQueryModule;
import com.yjx.module.SupplierUpdate;
import com.yjx.pojo.Part;
import com.yjx.pojo.SupplierManagement;
import com.yjx.pojo.User;
import com.yjx.service.SupplierService;
import com.yjx.util.Md5Password;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.sql.SQLOutput;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, SupplierManagement> implements SupplierService {
    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PartMapper partMapper;
    @Override
    public Result<Map<String, Object>> getAllSupplierManagement(SupplierQueryModule supplierQueryModule) {
        //进行参数检验
        int pageNum = supplierQueryModule.getPageNum() ==  null? 1 : supplierQueryModule.getPageNum();
        int pageSize = supplierQueryModule.getPageSize() == null? 10 : supplierQueryModule.getPageSize();

        String searchKeyword = supplierQueryModule.getSearchKeyword() == null? "" : supplierQueryModule.getSearchKeyword();
        String sortField = supplierQueryModule.getSortField();
        String sortOrder = supplierQueryModule.getSortOrder();
        if (supplierQueryModule.getSortField() == null || supplierQueryModule.getSortField().isEmpty()){
            sortField = "created_at";
        }
        if (supplierQueryModule.getSortOrder() == null || supplierQueryModule.getSortOrder().isEmpty()){
            sortOrder = "asc";
        }
        Page<SupplierManagement> page = new Page<>(pageNum, pageSize);

        IPage<SupplierManagement> pageData = supplierMapper.getAllSupplierManagement(page, searchKeyword, sortField, sortOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("supplierManagement", pageData.getRecords());
        result.put("count", pageData.getTotal());

        return Result.success(result);
    }

    @Override
    public Result<String> createSupplierManagement(SupplierAdd supplierAdd) {
        //检验参数合法性

        int supplierId = supplierAdd.getSupplierId();
        int partId = supplierAdd.getPartId();
        int supplyQuantity = supplierAdd.getSupplyQuantity();

        //检验供应商是否存在
        User user = userMapper.selectById(supplierId);
        if (user == null){
            return Result.fail("供应商不存在", 400);
        }
        if (!user.getRoleId().equals("5")){
            return Result.fail("该用户不是供应商", 400);
        }

        //检验配件是否存在
        Part part = partMapper.selectById(partId);
        if (part == null){
            return Result.fail("配件不存在", 400);
        }

        QueryWrapper<SupplierManagement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("part_id", partId);
        queryWrapper.eq("supplier_id", supplierId);
        SupplierManagement one = this.getOne(queryWrapper);
//        System.out.println(one);
        if (one != null){
            return Result.fail("该供应商和配件的组合已存在", 400);
        }

        if (supplyQuantity < 0){
            return Result.fail("数量不能小于0", 400);
        }

        SupplierManagement supplierManagement = new SupplierManagement();
        supplierManagement.setSupplierId(supplierId);
        supplierManagement.setPartId(partId);
        supplierManagement.setSupplyQuantity(supplyQuantity);
        supplierManagement.setCreatedAt(LocalDateTime.now());
        supplierManagement.setSupplierName(user.getUserName());
        supplierManagement.setPartName(part.getPartName());
        boolean save = this.save(supplierManagement);
        return save ? Result.success("供应商创建成功",null) : Result.fail("供应商创建失败", 500);
    }

    @Override
    public Result<String> updateSupplierManagement(@RequestBody SupplierUpdate supplierUpdate) {
        // 1. 基本参数校验
        if (supplierUpdate.getSupplierManagementId() == null) {
            return Result.fail("供应商管理ID不能为空", 400);
        }

        if (supplierUpdate.getSupplyQuantity() != null && supplierUpdate.getSupplyQuantity() < 0) {
            return Result.fail("供应数量不能小于0", 400);
        }

        // 2. 检查供应记录是否存在
        SupplierManagement existingRecord = this.getById(supplierUpdate.getSupplierManagementId());
        if (existingRecord == null) {
            return Result.fail("供应记录不存在", 404);
        }

        User user = userMapper.selectById(supplierUpdate.getSupplierId());
        // 3. 检查供应商是否存在且角色正确（如果supplierId有变化）
        if (supplierUpdate.getSupplierId() != null && !supplierUpdate.getSupplierId().equals(existingRecord.getSupplierId())) {

            if (user == null) {
                return Result.fail("供应商不存在", 400);
            }
            if (!"5".equals(user.getRoleId())) {
                return Result.fail("该用户不是供应商", 400);
            }
        }

        Part part = partMapper.selectById(supplierUpdate.getPartId());
        // 4. 检查配件是否存在（如果partId有变化）
        if (supplierUpdate.getPartId() != null && !supplierUpdate.getPartId().equals(existingRecord.getPartId())) {

            if (part == null) {
                return Result.fail("配件不存在", 400);
            }
        }

        // 5. 检查供应商-配件组合是否重复（如果供应商或配件有变化）
            QueryWrapper<SupplierManagement> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("part_id",
                    supplierUpdate.getPartId());
            queryWrapper.eq("supplier_id",
                    supplierUpdate.getSupplierId());
            queryWrapper.ne("supplier_management_id", supplierUpdate.getSupplierManagementId()); // 排除自身
        SupplierManagement duplicate = this.getOne(queryWrapper);
            System.out.println( duplicate);
            if (duplicate != null) {
                return Result.fail("该供应商和配件的组合已存在", 400);
            }
        existingRecord.setSupplierId(supplierUpdate.getSupplierId());
        existingRecord.setSupplierName(user.getUserName());
        existingRecord.setPartId(supplierUpdate.getPartId());
        existingRecord.setPartName(part.getPartName());
        // 6. 更新字段
        if (supplierUpdate.getSupplyQuantity() != null) {
            existingRecord.setSupplyQuantity(supplierUpdate.getSupplyQuantity());
        }
        existingRecord.setUpdatedAt(LocalDateTime.now());

        // 7. 执行更新
        boolean updated = this.updateById(existingRecord);
        return updated ? Result.success("供应记录更新成功", null) : Result.fail("供应记录更新失败", 500);
    }

    @Override
    public Result<String> deleteSupplierManagement(Integer supplierManagementId, Integer userId, String userPasswd) {
        // 1. 基本参数校验
        if (supplierManagementId == null) {
            return Result.fail("供应商管理ID不能为空", 400);
        }
        if (userId == null) {
            return Result.fail("用户ID不能为空", 400);
        }
        if (userPasswd == null || userPasswd.trim().isEmpty()) {
            return Result.fail("密码不能为空", 400);
        }

        // 2. 验证用户身份和密码
        User user = userMapper.selectById(userId);
//        System.out.println( user);
        if (user == null) {
            return Result.fail("用户不存在", 404);
        }

        // 密码验证（假设密码是MD5加密存储）
        String encryptedPassword = Md5Password.generateMD5(userPasswd);
//        System.out.println(encryptedPassword);
        if (!encryptedPassword.equals(user.getUserPasswordHash())) {
            return Result.fail("密码错误", 401);
        }

        // 3. 检查用户权限（只有管理员或特定角色可以删除）
        if (!"1".equals(user.getRoleId()) && !"2".equals(user.getRoleId())) {
            return Result.fail("没有删除权限", 403);
        }

        // 4. 检查供应记录是否存在
        SupplierManagement existingRecord = this.getById(supplierManagementId);
        if (existingRecord == null) {
            return Result.fail("供应记录不存在", 404);
        }

        // 5. 执行删除
        boolean deleted = this.removeById(supplierManagementId);
        return deleted ? Result.success("供应记录删除成功", null) : Result.fail("供应记录删除失败", 500);
    }
}
