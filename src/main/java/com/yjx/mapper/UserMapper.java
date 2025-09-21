package com.yjx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yjx.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 如需自定义SQL，可在此添加（例：根据ID查询用户）
    @Select("SELECT * FROM yjx_user WHERE user_id = #{userId}")
    User selectById(@Param("userId") Integer userId);

    @Select("""
        SELECT * FROM yjx_user 
        WHERE (#{userRole} IS NULL OR #{userRole} IN (1,3,4))
        AND (user_name LIKE CONCAT('%', #{searchKeyword}, '%') 
             OR user_email LIKE CONCAT('%', #{searchKeyword}, '%')
             OR user_phone LIKE CONCAT('%', #{searchKeyword}, '%'))
        ORDER BY 
            CASE WHEN #{sortField} = 'userId' AND #{sortOrder} = 'asc' THEN user_id END ASC,
            CASE WHEN #{sortField} = 'userId' AND #{sortOrder} = 'desc' THEN user_id END DESC,
            CASE WHEN #{sortField} = 'userName' AND #{sortOrder} = 'asc' THEN user_name END ASC,
            CASE WHEN #{sortField} = 'userName' AND #{sortOrder} = 'desc' THEN user_name END DESC,
            CASE WHEN #{sortField} = 'userCreatedAt' AND #{sortOrder} = 'asc' THEN user_created_at END ASC,
            CASE WHEN #{sortField} = 'userCreatedAt' AND #{sortOrder} = 'desc' THEN user_created_at END DESC,
            user_created_at DESC
    """)
    IPage<User> getAllUsersById(IPage<User> page,
                                @Param("userId") Integer userId,
                                @Param("userRole") Integer userRole,
                                @Param("searchKeyword") String searchKeyword,
                                @Param("sortField") String sortField,
                                @Param("sortOrder") String sortOrder);
}
