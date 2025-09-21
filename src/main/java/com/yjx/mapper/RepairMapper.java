package com.yjx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjx.module.ReceptionistVO;
import com.yjx.pojo.Repair;
import com.yjx.pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RepairMapper extends BaseMapper<Repair> {
    //@Param标签是 MyBatis 框架提供的一个注解，用于给Mapper接口中的方法参数命名。

    /**
     *分页査询维修单:支持权限过滤(roleId=1/3查全部，其他查自己)、搜索、排序
     * @param page 分页参数(页码、每页条数)
     * @param userId 当前登录用户ID(用于权限过滤)*
     * @param searchKeyword 搜索关键词(模糊査手机型号、问题描述)
     * @param sortField 排广字段(如createdAt、 requestId)
     * @param sortOrder 排序方向(asc/desc)
     * @return 分页结果(含数据列表和总条数)
     */
    @Select("""
    SELECT 
        rr.*, 
        u.user_name AS receptionistName 
        FROM yjx_repair_request rr
        LEFT JOIN yjx_user u ON rr.receptionist_id = u.user_id 
        LEFT JOIN yjx_user cu ON cu.user_id = #{userId}
        WHERE 1=1 
        AND ( cu.role_id IN (1,3) OR rr.user_id = #{userId})
        AND ( rr.phone_model LIKE CONCAT('%', #{searchKeyword}, '%')
              OR rr.phone_issue_description LIKE CONCAT('%', #{searchKeyword}, '%') )
        ORDER BY
            CASE WHEN #{sortField} IS NOT NULL AND #{sortOrder} IS NOT NULL
                THEN CASE #{sortField}
                    WHEN 'createdAt' THEN rr.created_at
                    WHEN 'requestId' THEN rr.request_id
                    ELSE rr.created_at END
            ELSE rr.created_at END ${sortOrder == 'desc' ? 'DESC' : 'ASC'}
""")
    IPage<Repair> selectRepairByCondition(
            Page<Repair> page,
            @Param("userId") Integer userId,
            @Param("searchKeyword") String searchKeyword,
            @Param("sortField") String sortField,
            @Param("sortOrder") String sortOrder);


    /**
     * 获取所有接待员信息
     * @return 接待员信息列表
     */
    @Select("""
    SELECT 
        user_id AS userId,
        user_name AS userName
    FROM yjx_user
    WHERE role_id = 3
    GROUP BY user_id, user_name
""")
    List<ReceptionistVO> getAllReceptionist();

    /**
     * 删除指定ID的维修单
     * @param repairId 维修单ID
     */
    @Delete("DELETE FROM yjx_repair_request " +
            "WHERE request_id = #{repairId}" +
            " AND (#{userId} IN (1,3) OR user_id = #{userId})")
    int deleteRepairById(@Param("repairId") Integer repairId, @Param("userId") Integer userId);

    /**
     * 根据ID查询维修单信息
     * @param repairId 维修单ID
     * @return 维修单信息
     */
    @Select("SELECT * FROM yjx_repair_request WHERE request_id = #{repairId}")
    Repair selectRepairById(@Param("repairId") Integer repairId);
}
