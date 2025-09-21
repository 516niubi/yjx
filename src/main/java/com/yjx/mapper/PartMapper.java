package com.yjx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjx.pojo.Part;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PartMapper extends BaseMapper<Part> {

    @Select("""
    SELECT 
        ya.*
    FROM  yjx_parts ya
    WHERE 1=1
    AND (#{userId} IN (1,5,8))
    AND (
        ya.part_name LIKE CONCAT('%', #{searchKeyword},'%')
        OR ya.part_description LIKE CONCAT('%', #{searchKeyword},'%')
    )
    ORDER BY
        CASE WHEN #{sortField} IS NOT NULL AND #{sortOrder} IS NOT NULL
            THEN CASE #{sortField}
                WHEN 'createdAt' THEN ya.created_at
                WHEN 'part_id' THEN ya.part_id
                ELSE ya.created_at END
                ELSE ya.created_at END 
                ${sortOrder == 'desc' ? 'DESC' : 'ASC'}
""")
    IPage<Part> getAllPartsInfo(Page<Part> page,
                                @Param("userId") Integer userId,
                                @Param("searchKeyword") String searchKeyword,
                                @Param("sortField") String sortField,
                                @Param("sortOrder") String sortOrder);
}