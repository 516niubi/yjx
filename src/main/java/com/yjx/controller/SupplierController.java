package com.yjx.controller;

import com.yjx.module.SupplierAdd;
import com.yjx.module.SupplierQueryModule;
import com.yjx.module.SupplierUpdate;
import com.yjx.service.SupplierService;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/supplier")
public class SupplierController {
    @Autowired
    private SupplierService supplierService;

    @GetMapping("/getAllSupplierManagement")
    public Result<Map<String, Object>> getAllSupplierManagementInfo(@ModelAttribute SupplierQueryModule supplierQueryModule) {
        return supplierService.getAllSupplierManagement(supplierQueryModule);
    }

    @PostMapping("/createSupplierManagement")
    public Result<String> createSupplierManagement(@RequestBody SupplierAdd supplierAdd) {
        return supplierService.createSupplierManagement(supplierAdd);
    }

    @PostMapping("/updateSupplierManagement")
    public Result<String> updateSupplierManagement(@RequestBody SupplierUpdate supplierUpdate) {
        return supplierService.updateSupplierManagement(supplierUpdate);
    }

    @PostMapping("/deleteSupplierManagement")
    public Result<String> deleteSupplierManagement(
            @RequestParam Integer supplierManagementId,
            @RequestParam Integer userId,
            @RequestParam String userPasswd) {
        return supplierService.deleteSupplierManagement(supplierManagementId, userId, userPasswd);
    }
}
