package com.yjx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjx.pojo.RepairManagement;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ManagementMapper extends BaseMapper<RepairManagement> {

    @Select("""
        SELECT rm.*, u.user_name AS customerName, rr.phone_model AS phoneModel ,rs.status_name AS statusName
                FROM yjx_repair_management rm
                LEFT JOIN yjx_repair_request rr ON rm.repair_request_id = rr.request_id
                LEFT JOIN yjx_user u ON u.user_id = rr.user_id
        		LEFT JOIN yjx_repair_status rs ON rr.request_status = rs.status_id
                WHERE 1=1
        AND (rr.phone_model LIKE CONCAT('%', #{searchKeyword}, '%') 
             OR u.user_name LIKE CONCAT('%', #{searchKeyword}, '%') 
             OR rm.repair_notes LIKE CONCAT('%', #{searchKeyword}, '%') 
        )
        ORDER BY
            CASE WHEN #{sortField} IS NOT NULL AND #{sortOrder} IS NOT NULL 
                THEN CASE #{sortField}
                    WHEN 'createAt' THEN rm.created_at
                    WHEN 'repairId' THEN rm.repair_id
                    WHEN 'userName' THEN u.user_name
                    ELSE rm.created_at END
                ELSE rm.created_at END
                ${sortOrder == 'desc' ? 'DESC' : 'ASC'}    
""")
    IPage<RepairManagement> getALLRepairManagementInfo(Page<RepairManagement> page,
                                                       @Param("userId") Integer userId,
                                                       @Param("searchKeyword") String searchKeyword,
                                                       @Param("sortField") String sortField,
                                                       @Param("sortOrder") String sortOrder);

    @Delete("""
        DELETE FROM yjx_repair_management WHERE repair_id = #{repairId}
""")
   int deleteByRepairId(Integer repairId);


}
