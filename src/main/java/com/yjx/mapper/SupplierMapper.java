package com.yjx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjx.pojo.SupplierManagement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SupplierMapper extends BaseMapper<SupplierManagement> {


    @Select("""
        SELECT 
            sm.*,
            u.user_name AS supplierName,
            p.part_name AS partName
        FROM yjx_supplier_management sm
        LEFT JOIN yjx_user u ON sm.supplier_id = u.user_id
        AND u.role_id  = 5
        LEFT JOIN yjx_parts p ON sm.part_id = p.part_id 
        WHERE 1=1
        AND ( CAST(sm.supplier_id AS CHAR) LIKE CONCAT('%', #{searchKeyword}, '%')
              OR CAST(sm.part_id AS CHAR) LIKE CONCAT('%', #{searchKeyword}, '%'))   
        ORDER BY 
            CASE WHEN #{sortField} IS NOT NULL AND #{sortOrder} IS NOT NULL
                THEN CASE #{sortField}
                    WHEN 'created_at' THEN sm.created_at
                    WHEN 'supplier_management_id' THEN sm.supplier_management_id
                    WHEN 'part_id' THEN sm.part_id
                    WHEN 'supplier_id' THEN sm.supplier_id
                    ELSE sm.created_at END
              ELSE sm.created_at END
              ${sortOrder == 'desc' ? 'DESC' : 'ASC'} 
""")
    IPage<SupplierManagement> getAllSupplierManagement(Page<SupplierManagement> page,
                                                       @Param("searchKeyword") String searchKeyword,
                                                       @Param("sortField") String sortField,
                                                       @Param("sortOrder") String sortOrder);

}
