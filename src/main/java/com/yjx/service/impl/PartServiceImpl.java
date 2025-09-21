package com.yjx.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yjx.mapper.PartMapper;
import com.yjx.mapper.UserMapper;
import com.yjx.module.PartAdd;
import com.yjx.module.PartUpdateVTO;
import com.yjx.pojo.Part;
import com.yjx.pojo.User;
import com.yjx.service.PartService;
import com.yjx.util.Md5Password;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class PartServiceImpl extends ServiceImpl<PartMapper, Part> implements PartService {

    @Autowired
    private PartMapper partMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Map<String, Object> getAllPartsInfo(Integer userId, Integer userRole, String searchKeyword, Integer pageNum, Integer pageSize, String sortField, String sortOrder) {
        if (!(userRole == 1 || userRole == 3 || userRole == 4)) {
            return null;
        }

        int pNum = pageNum == null ? 1 : pageNum;
        int pSize = pageSize == null ? 10 : pageSize;
        String keyword = searchKeyword == null ? "" : searchKeyword;
        String sField = sortField == null || sortField.trim().isEmpty() ? "created_at" : sortField;
        String sOrder = sortOrder == null || sortOrder.trim().isEmpty() ? "desc" : sortOrder;

        Page<Part> page = new Page<>(pNum, pSize);
        IPage<Part> partPage = partMapper.getAllPartsInfo(page, userId, keyword, sField, sOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("records", partPage.getRecords());
        result.put("total", partPage.getTotal());
        return result;
    }

    @Override
    public Result<String> addPart(PartAdd partAdd) {
        //如果输入的配件价格 配件库存 供应商编号不合法即为空时 不能添加成功
//        if (partAdd.getPartPrice() == null || partAdd.getPartPrice() == ) {}
        System.out.println(partAdd);
        if (partAdd.getPartName() == null || partAdd.getPartName().trim().isEmpty()) {
            return Result.fail("配件名称不能为空", 400);
        }
        System.out.println(partAdd);

        if (partAdd.getPartName().length() > 20) {
            return Result.fail("配件名称过长", 400);
        }


        Part part = new Part();
        part.setPartName(partAdd.getPartName());
        part.setPartPrice(partAdd.getPartPrice());
        part.setStockQuantity(partAdd.getStockQuantity());
        part.setSupplierId(partAdd.getSupplierId());
        part.setCreatedAt(LocalDateTime.now());
        part.setUpdatedAt(LocalDateTime.now());

        boolean saved = this.save(part);
        return saved ? Result.success("添加成功", null) : Result.fail("添加失败", 500);
    }

    @Override
    public Result<String> updatePart(PartUpdateVTO partUpdateVTO) {
        Part part = this.getById(partUpdateVTO.getPartId());
        if (part == null) {
            return Result.fail("配件不存在", 400);
        }

        part.setPartName(partUpdateVTO.getPartName());
        part.setPartDescription(partUpdateVTO.getPartDescription());
        part.setPartPrice(Double.parseDouble(partUpdateVTO.getPartPrice()));
        part.setStockQuantity(Integer.parseInt(partUpdateVTO.getStockQuantity()));
        part.setSupplierId(Integer.parseInt(partUpdateVTO.getSupplierId()));
        part.setUpdatedAt(LocalDateTime.now());

        boolean updated = this.updateById(part);
        return updated ? Result.success("更新成功", null) : Result.fail("更新失败", 500);
    }

    @Override
    public Result<String> deletePart(Integer partId) {
        if (partId == null ) {return Result.fail("参数不能为空", 400);}

        boolean removed = this.removeById(partId);
        return removed ? Result.success("删除成功", null) : Result.fail("删除失败", 500);
    }
}