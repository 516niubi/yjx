package com.yjx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yjx.module.SupplierAdd;
import com.yjx.module.SupplierQueryModule;
import com.yjx.module.SupplierUpdate;
import com.yjx.pojo.SupplierManagement;
import com.yjx.util.Result;

import java.util.Map;

public interface SupplierService extends IService<SupplierManagement> {

    //获取所有供应商信息
    Result<Map<String, Object>> getAllSupplierManagement(SupplierQueryModule supplierQueryModule);

    //创建供应订单
    Result<String> createSupplierManagement(SupplierAdd supplierAdd);

    //更新供应订单
    Result<String> updateSupplierManagement(SupplierUpdate supplierUpdate);

    //删除供应订单
    Result<String> deleteSupplierManagement(Integer supplierManagementId, Integer userId, String userPasswd);
}
