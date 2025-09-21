package com.yjx.util;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * 用户信息验证工具类
 * 使用统一的 Result 对象返回验证结果
 */

public class UserInfoValidator {

    // 密码强度要求：至少一个字母，可以包含数字和特殊字符
    private static final String PASSWORD_PATTERN = "^(?=.*[a-zA-Z]).+$";

    // 用户名要求：4-20个字符，可以包含字母、数字、下划线和连字符
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_-]{4,20}$";

    // 邮箱验证正则表达式
    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    // 手机号验证（中国手机号格式）
    private static final String PHONE_PATTERN = "^1[3-9]\\d{9}$";

    // 验证错误状态码
    public static final int VALIDATION_ERROR_CODE = 400;

    /**
     * 验证密码强度
     * 要求：至少包含一个字母，最小长度6位
     *
     * @param password 待验证的密码
     * @return 验证结果
     */
    public static Result<String> validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return Result.fail("密码不能为空", VALIDATION_ERROR_CODE);
        }

        if (password.length() < 6) {
            return Result.fail("密码长度至少6位", VALIDATION_ERROR_CODE);
        }

        Pattern pattern = Pattern.compile(PASSWORD_PATTERN);
        Matcher matcher = pattern.matcher(password);

        if (!matcher.matches()) {
            return Result.fail("密码必须包含至少一个字母", VALIDATION_ERROR_CODE);
        }

        return Result.success("密码格式正确", null);
    }

    /**
     * 验证用户名格式
     * 要求：4-20个字符，只能包含字母、数字、下划线和连字符
     *
     * @param username 待验证的用户名
     * @return 验证结果
     */
    public static Result<String> validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Result.fail("用户名不能为空", VALIDATION_ERROR_CODE);
        }

        Pattern pattern = Pattern.compile(USERNAME_PATTERN);
        Matcher matcher = pattern.matcher(username);

        if (!matcher.matches()) {
            return Result.fail("用户名格式不正确（4-20位，只能包含字母、数字、下划线和连字符）", VALIDATION_ERROR_CODE);
        }

        return Result.success("用户名格式正确", null);
    }

    /**
     * 验证邮箱格式
     *
     * @param email 待验证的邮箱
     * @return 验证结果
     */
    public static Result<String> validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Result.fail("邮箱不能为空", VALIDATION_ERROR_CODE);
        }

        Pattern pattern = Pattern.compile(EMAIL_PATTERN);
        Matcher matcher = pattern.matcher(email);

        if (!matcher.matches()) {
            return Result.fail("邮箱格式不正确", VALIDATION_ERROR_CODE);
        }

        return Result.success("邮箱格式正确", null);
    }

    /**
     * 验证手机号格式（中国手机号）
     *
     * @param phone 待验证的手机号
     * @return 验证结果
     */
    public static Result<String> validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return Result.fail("手机号不能为空", VALIDATION_ERROR_CODE);
        }

        Pattern pattern = Pattern.compile(PHONE_PATTERN);
        Matcher matcher = pattern.matcher(phone);

        if (!matcher.matches()) {
            return Result.fail("手机号格式不正确（请输入中国大陆手机号）", VALIDATION_ERROR_CODE);
        }

        return Result.success("手机号格式正确", null);
    }

}