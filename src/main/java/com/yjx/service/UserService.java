package com.yjx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yjx.module.LoginUser;
import com.yjx.module.UserQueryModule;
import com.yjx.pojo.User;
import com.yjx.util.Result;

import java.util.Map;

public interface UserService extends IService<User> {

    LoginUser login(String usernameOrEmail, String password);

    Result<String> register(String userName, String userEmail, String userPasswordHash);

    Result<Map<String, Object>> getAllUsers(UserQueryModule userQueryModule);

    // 新增方法
    Result<String> updateUser(User user);

    Result<String> deleteUser(Integer userId);
}