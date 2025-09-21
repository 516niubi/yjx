package com.yjx.controller;

import com.yjx.module.LoginUser;
import com.yjx.module.RegisterUser;
import com.yjx.module.UserQueryModule;
import com.yjx.pojo.User;
import com.yjx.service.UserService;
import com.yjx.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginUser> login(@RequestParam String usernameOrEmail, @RequestParam String password){
        LoginUser user = userService.login(usernameOrEmail,password);
        System.out.println("用户名或密码：" + usernameOrEmail + " " + password);
        if (user == null){
            System.out.println("登录失败");
            return Result.fail("用户名或密码错误",400);
        }
        System.out.println("登录成功");
        return Result.success(user);
    }

    @PostMapping("/createUser")
    public Result<String> register(@RequestBody RegisterUser registerUser){
        System.out.println("用户名：" + registerUser.getUserName() + " " + "邮箱：" + registerUser.getUserEmail() + " " + "密码：" + registerUser.getUserPasswordHash());
        return userService.register(registerUser.getUserName(),registerUser.getUserEmail(),registerUser.getUserPasswordHash());
    }

    @GetMapping("/getAllUsers")
    public Result<Map<String, Object>> getAllUsers(@ModelAttribute UserQueryModule userQueryModule){
        return userService.getAllUsers(userQueryModule);
    }

    // 新增端点
    @PostMapping("/updateUser")
    public Result<String> updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @DeleteMapping("/delete/{userId}")
    public Result<String> deleteUser(@PathVariable Integer userId) {
        return userService.deleteUser(userId);
    }
}