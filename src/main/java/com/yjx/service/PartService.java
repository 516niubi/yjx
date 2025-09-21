package com.yjx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yjx.module.PartAdd;
import com.yjx.module.PartUpdateVTO;
import com.yjx.pojo.Part;
import com.yjx.util.Result;

import java.util.Map;

public interface PartService extends IService<Part> {

    Map<String, Object> getAllPartsInfo(Integer userId, Integer userRole, String searchKeyword, Integer pageNum, Integer pageSize, String sortField, String sortOrder);

    Result<String> addPart(PartAdd partAdd);

    Result<String> updatePart(PartUpdateVTO partUpdateVTO);

    Result<String> deletePart(Integer partId);
}