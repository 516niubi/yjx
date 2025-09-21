package com.yjx.controller;

import com.yjx.module.PartAdd;
import com.yjx.module.PartUpdateVTO;
import com.yjx.service.PartService;
import com.yjx.util.Result;
import jakarta.websocket.server.PathParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;



@RestController
@RequestMapping("/parts")
public class PartController {

    @Autowired
    private PartService partService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getAllParts(
            @RequestParam("userId") Integer userId,
            @RequestParam("userRole") Integer userRole,
            @RequestParam(value = "searchKeyword", required = false) String searchKeyword,
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "sortField", required = false) String sortField,
            @RequestParam(value = "sortOrder", required = false) String sortOrder) {

        Map<String, Object> data = partService.getAllPartsInfo(userId, userRole, searchKeyword, pageNum, pageSize, sortField, sortOrder);
        return Result.success(data);
    }

    @PostMapping("/addPart")
    public Result<String> addPart(@RequestBody PartAdd partAdd) {
        return partService.addPart(partAdd);
    }

    @PostMapping("/updatePart")
    public Result<String> updatePart(@RequestBody PartUpdateVTO partUpdateVTO) {
        return partService.updatePart(partUpdateVTO);
    }

    @DeleteMapping ("/delete/{partId}")
    public Result<String> deletePart(@PathVariable("partId") Integer partId) {
        return partService.deletePart(partId);
    }
}