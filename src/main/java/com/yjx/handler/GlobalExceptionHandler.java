package com.yjx.handler;

import com.yjx.util.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Object> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        // 记录简要日志而不是完整堆栈
        logger.warn("数据完整性约束违反: {}", e.getMessage());

        if (e.getMessage().contains("foreign key constraint fails")) {
            return Result.fail("该记录存在关联数据，无法删除", 400);
        }
        return Result.fail("数据操作违反完整性约束", 400);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handleJsonParseError(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof com.fasterxml.jackson.databind.JsonMappingException) {
            String message = "请求参数格式错误，请检查输入数据类型是否正确";
            Result<String> error = Result.fail(message, 400);
            return error;
        }
        return Result.fail("请求参数格式错误，请检查输入数据类型是否正确", 400);
    }


    // 保留通用异常处理
    @ExceptionHandler(Exception.class)
    public Result<Object> handler(Exception e){
        // 记录异常但不输出完整堆栈到控制台
        logger.error("系统异常: {}", e.getMessage());
        return Result.fail(e.getMessage(), 505);
    }
}
