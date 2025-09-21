package com.yjx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.yjx.mapper.RepairMapper;
import com.yjx.mapper.UserMapper;
import com.yjx.module.ReceptionistVO;
import com.yjx.module.RepairAdd;
import com.yjx.module.RepairQueryModule;
import com.yjx.pojo.Repair;
import com.yjx.pojo.User;
import com.yjx.service.RepairService;
import com.yjx.service.UserService;
import com.yjx.util.Md5Password;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Map;
@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {

    @Autowired
    private RepairMapper repairMapper;
    @Autowired
    private UserMapper userMapper;


    @Override
    public Result<Map<String, Object>> getRepairListByCondition(RepairQueryModule repairQueryModule) {
        //1.处理分页参数 避免null或负数 设置默认值 页码默认1 每页默认10条
        int pageNum = repairQueryModule.getPageNum() == null || repairQueryModule.getPageNum() < 1 ? 1 : repairQueryModule.getPageNum();
        int pageSize = repairQueryModule.getPageSize() == null || repairQueryModule.getPageSize() < 1 ? 10 : repairQueryModule.getPageSize();

        //Page泛型用维修单实体类
        Page<Repair> page =  new Page<>(pageNum, pageSize);//创建分页对象


        //2.处理搜索关键纸 避免null导致SQL语法错误 null时设为空字符串
        String searchKeyword= repairQueryModule.getSearchKeyword() == null ? "" : repairQueryModule.getSearchKeyword();

        //3.处理排列参数 默认按创建时间降序 避免null
        String sortField = repairQueryModule.getSortField();
        String sortOrder = repairQueryModule.getSortOrder();
        //如果未传入排序参数 则默认按创建时间降序
        if (sortField == null || sortField.isEmpty()) {
            sortField = "createdAt";
        }
        if (sortOrder == null || (!sortOrder.equalsIgnoreCase("asc") && !sortOrder.equalsIgnoreCase("desc"))) {
            sortOrder = "desc";
        }

        //4，调用Mapper层查询 传递分页参数+权限条件+搜索条件+排序参数
        //核心权限逻辑：roleId1=1或3查全部 其他查自己

        IPage<Repair> Page = repairMapper.selectRepairByCondition(
                page,                           //分页对象(控制页码、每页条数)
                repairQueryModule.getUserId(),  //当前登录用户ID(用于权限过滤)
                searchKeyword,                  //搜索关键词(模糊査手机型号/问题描述)
                sortField,                      //排序字段(如createdAt、requestId)
                sortOrder                       //排序方向(asc/desc)
        );

        //5.封装响应数据 与前端期望的结构对齐
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("repairRequest", Page.getRecords()); //维修单列表数据
        responseMap.put("count", Page.getTotal());

        //6.返回成功响应
        return Result.success(responseMap);
    }

    @Override
    public boolean deleteRepair(Integer repairId,Integer userId, String password) {
        //校验参数 避免null导致异常
        if (repairId == null || userId == null || password == null || password.trim().isEmpty()) {
            throw new IllformedLocaleException("删除参数不能为空");
        }
        //判断用户输入的密码是否正确
        //获取当前登录用户的密码
        User user = userMapper.selectById(userId);
        if (user == null){
            throw new RuntimeException("当前用户不存在");
        }
        String encryptedPassword = Md5Password.generateMD5(password);
        //比对密码 如果密码错误 则返回false
        if (!encryptedPassword.equals(user.getUserPasswordHash())) {
            throw new RuntimeException("密码错误,删除失败");
        }
        int deleted = repairMapper.deleteRepairById(repairId, userId);
        return deleted > 0;
    }

    /**
     * 创建维修单
     * @param repairAdd
     * @return
     */
    @Override
    public Boolean createRepair(RepairAdd repairAdd) {
        Repair repair = new Repair();
        repair.setUserId(repairAdd.getUserId());
        repair.setReceptionistId(repairAdd.getReceptionistId());
        repair.setPhoneModel(repairAdd.getPhoneModel());
        repair.setPhoneIssueDescription(repairAdd.getPhoneIssueDescription());
        repair.setRequestStatus(1);
        repair.setCreatedAt(java.time.LocalDateTime.now());
        repair.setUpdatedAt(java.time.LocalDateTime.now());
        boolean save = this.save(repair);
        return save;
    }

    @Override
    public List<ReceptionistVO> getAllReceptionist(){
        return repairMapper.getAllReceptionist();
    }


}
