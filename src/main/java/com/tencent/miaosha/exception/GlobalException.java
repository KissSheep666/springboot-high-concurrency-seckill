package com.tencent.miaosha.exception;

import com.tencent.miaosha.utils.CodeMsg;

/**
 * 全局业务异常
 *
 * 继承 RuntimeException（非受检异常），无需在方法签名上声明 throws。
 * 携带 CodeMsg 对象（包含错误码和错误信息），由 GlobalExceptionHandler 统一拦截处理。
 *
 * 这样 Service 层可以干净地 throw，不用到处 try-catch + return 错误码。
 */
public class GlobalException extends RuntimeException {

    private CodeMsg cm;

    public GlobalException(CodeMsg cm) {
        this.cm = cm;
    }

    public CodeMsg getCm() {
        return cm;
    }

    public void setCm(CodeMsg cm) {
        this.cm = cm;
    }
}
