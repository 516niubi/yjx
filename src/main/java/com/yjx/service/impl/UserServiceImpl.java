package com.yjx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yjx.PhoneRepairApplication;
import com.yjx.mapper.UserMapper;

import com.yjx.module.LoginUser;
import com.yjx.module.UserQueryModule;
import com.yjx.pojo.User;
import com.yjx.service.UserService;
import com.yjx.util.Md5Password;
import com.yjx.util.Result;
import com.yjx.util.UserInfoValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service // 标记为服务层组件
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public LoginUser login(String usernameOrEmail, String password) {
        // 1. 根据账号或邮箱查询用户（MyBatis-Plus的条件构造器）
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", usernameOrEmail) // 匹配用户名
                .or() // 或
                .eq("user_email", usernameOrEmail); // 匹配邮箱
        User user = this.getOne(queryWrapper); // 执行查询

        // 2. 校验用户是否存在
        if (user == null) {
            return null; // 用户名/邮箱不存在
        }

        // 3. 校验密码（MD5加密后比对，避免明文存储密码）
        String encryptedPassword = Md5Password.generateMD5(password);
        if (!encryptedPassword.equals(user.getUserPasswordHash())) {
            return null; // 密码错误
        }

        // 4. 封装登录用户信息（返回给前端，隐藏敏感字段如密码）
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUserName(user.getUserName());
        loginUser.setUserEmail(user.getUserEmail());
        loginUser.setRoleId(user.getRoleId()); // 角色ID（用于后续权限控制）
        loginUser.setUserBio(user.getUserBio());
        loginUser.setUserPhone(user.getUserPhone());

        return loginUser; // 登录成功，返回用户信息
    }

    @Override
    public Result<String> register(String userName, String userEmail, String userPasswordHash) {
        //判断用户名是否已存在
        User user = this.getOne(new QueryWrapper<User>().eq("user_name", userName));
        System.out.println("用户名：" + userName);
        if (user != null) {
            System.out.println("用户名已存在");
            return Result.fail("用户名已存在", 400);
        }
        //判断邮箱是否已存在
        user = this.getOne(new QueryWrapper<User>().eq("user_email", userEmail));
        if (user != null) {
            System.out.println("邮箱已存在");
            return Result.fail("邮箱已存在", 400);
        }

        //验证用户名 密码 邮件的合法性
        Result<String> nameResult = UserInfoValidator.validateUsername(userName);
        if (!nameResult.getCode().equals(200)){
            return Result.fail(nameResult.getMsg(), 400);
        }

        Result<String> passwordResult = UserInfoValidator.validatePassword(userPasswordHash);
        if (!passwordResult.getCode().equals(200)){
            return Result.fail(passwordResult.getMsg(), 400);
        }
        Result<String> emailResult = UserInfoValidator.validateEmail(userEmail);
        if (!emailResult.getCode().equals(200)){
            return Result.fail(emailResult.getMsg(), 400);
        }


        User newUser = new User();
        newUser.setUserName(userName);
        newUser.setUserEmail(userEmail);
        newUser.setUserPasswordHash(Md5Password.generateMD5(userPasswordHash));
        newUser.setRoleId("2");
        boolean save = this.save(newUser);

        return save ? Result.success("注册成功") : Result.fail("注册失败", 500);
    }

    @Override
    public Result<Map<String, Object>> getAllUsers(UserQueryModule userQueryModule) {
        try {
            int userId = userQueryModule.getUserId();
            int userRole = userQueryModule.getUserRole();

            // 处理参数
            int pageNum = userQueryModule.getPageNum() == null ? 1 : userQueryModule.getPageNum();
            int pageSize = userQueryModule.getPageSize() == null ? 10 : userQueryModule.getPageSize();

            String searchKeyword = userQueryModule.getSearchKeyword() == null ? "" : userQueryModule.getSearchKeyword();
            String sortField = userQueryModule.getSortField();
            String sortOrder = userQueryModule.getSortOrder();

            // 如果未传入排序参数 则默认按创建时间降序
            if (sortField == null || sortField.isEmpty()) {
                sortField = "userCreatedAt";
            }
            if (sortOrder == null || (!sortOrder.equalsIgnoreCase("asc") && !sortOrder.equalsIgnoreCase("desc"))) {
                sortOrder = "desc";
            }

            // 创建分页对象
            Page<User> page = new Page<>(pageNum, pageSize);

            IPage<User> pageData = userMapper.getAllUsersById(page, userId, userRole, searchKeyword, sortField, sortOrder);

            Map<String, Object> result = new HashMap<>();
            result.put("userList", pageData.getRecords());
            result.put("count", pageData.getTotal());

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取用户列表失败", 500);
        }
    }

    @Override
    public Result<String> updateUser(User user) {

            if (user.getUserId() == null) {
                return Result.fail("用户ID不能为空", 400);
            }

            // 检查邮箱是否已被其他用户使用
            User existingUser = this.getOne(new QueryWrapper<User>()
                    .eq("user_email", user.getUserEmail())
                    .ne("user_id", user.getUserId()));
            if (existingUser != null) {
                return Result.fail("邮箱已被其他用户使用", 400);
            }
            //检验修改过的用户名 邮件 手机号 的合法性
            Result<String> nameResult = UserInfoValidator.validateUsername(user.getUserName());
            if (!nameResult.getCode().equals(200)){
                return Result.fail(nameResult.getMsg(), 400);
            }

            Result<String> emailResult = UserInfoValidator.validateEmail(user.getUserEmail());
            if (!emailResult.getCode().equals(200)){
                return Result.fail(emailResult.getMsg(), 400);
            }

            Result<String> phoneResult = UserInfoValidator.validatePhone(user.getUserPhone());
            if (!phoneResult.getCode().equals(200)){
                return Result.fail(phoneResult.getMsg(), 400);
            }

            boolean updated = this.updateById(user);
            return updated ? Result.success("用户更新成功") : Result.fail("用户更新失败", 500);

    }

    @Override
    public Result<String> deleteUser(Integer userId) {

            if (userId == null) {
                return Result.fail("用户ID不能为空", 400);
            }
            boolean deleted = this.removeById(userId);
            return deleted ? Result.success("用户删除成功") : Result.fail("用户删除失败", 600);
    }
}