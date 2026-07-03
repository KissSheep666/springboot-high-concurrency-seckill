package com.tencent.miaosha.exception;

import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.Result;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.validation.BindException;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 全局异常处理器
 *
 * 核心注解：
 *   @ControllerAdvice：增强所有 Controller，拦截它们抛出的异常
 *   @ExceptionHandler：指定拦截的异常类型
 *   @ResponseBody：返回 JSON 而非视图页面
 *
 * 为什么需要全局异常处理器？
 *   如果没有它：
 *     Controller → Service 抛异常 → 前端看到 500 错误页面（不友好）
 *   有了它：
 *     Controller → Service 抛异常 → 全局捕获 → 返回统一的 Result JSON
 *     { "code": 500100, "msg": "手机号不存在", "data": null }
 *
 * 好处：
 *   1. 统一错误响应格式
 *   2. 业务代码中不需要 try-catch，直接 throw
 *   3. 异常信息集中管理（CodeMsg 枚举）
 */
@ControllerAdvice
@ResponseBody
public class GlobalExceptionHandler {

    /**
     * 拦截所有 Exception
     *
     * 分三种情况处理：
     *   1. GlobalException（业务异常）→ 取出 CodeMsg，返回对应的错误信息
     *   2. BindException（参数校验异常，@Valid 触发的 JSR303）→ 返回第一条校验失败信息
     *   3. 其他未知异常 → 返回 SERVER_ERROR
     *
     * @param request HTTP 请求对象
     * @param e       捕获到的异常
     * @return 统一错误响应 Result<String>
     */
    @ExceptionHandler(value = Exception.class)
    public Result<String> exceptionHandler(HttpServletRequest request, Exception e) {
        e.printStackTrace();

        // 情况一：业务异常（我们在 Service 层手动 throw 的 GlobalException）
        if (e instanceof GlobalException) {
            GlobalException ex = (GlobalException) e;
            return Result.error(ex.getCm());
        }

        // 情况二：JSR303 参数校验异常（@Valid + @IsMobile 等触发的）
        if (e instanceof BindException) {
            BindException ex = (BindException) e;
            List<ObjectError> errors = ex.getAllErrors();
            // 取第一条校验错误信息
            ObjectError error = errors.get(0);
            String msg = error.getDefaultMessage();
            // fillArgs 用于动态填充错误消息中的占位符
            return Result.error(CodeMsg.BIND_ERROR.fillArgs(msg));
        }

        // 情况三：其他未预期的异常（如 NPE、数据库连接失败等）
        return Result.error(CodeMsg.SERVER_ERROR);
    }
}
