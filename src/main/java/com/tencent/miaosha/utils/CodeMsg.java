package com.tencent.miaosha.utils;

/**
 * 错误码 + 错误信息枚举
 *
 * 统一管理项目中所有错误码，分为四大类：
 *   5001XX：通用异常（服务器错误、参数校验、非法请求、频繁访问）
 *   5002XX：登录模块异常（手机号为空/格式错误/不存在、密码错误、Session过期）
 *   5003XX：订单模块异常
 *   5005XX：秒杀模块异常（库存清零、重复秒杀、秒杀失败）
 *
 * 设计优势：
 *   1. 集中管理：所有错误码在一个文件中，修改方便
 *   2. 分类清晰：按模块分号段，便于排查
 *   3. 可扩展：新增错误只需添加一个 static CodeMsg
 *
 * fillArgs 方法用于动态填充错误消息中的占位符
 * 例：BIND_ERROR = (500102, "参数校验异常：%s")
 *     BIND_ERROR.fillArgs("手机号格式错误") → (500102, "参数校验异常：手机号格式错误")
 */
public class CodeMsg {

    private int code;
    private String msg;

    // ========== 通用异常：5001XX ==========
    public static CodeMsg SUCCESS = new CodeMsg(0, "success");
    public static CodeMsg SERVER_ERROR = new CodeMsg(500101, "服务器异常");
    public static CodeMsg BIND_ERROR = new CodeMsg(500102, "参数校验异常：%s");
    public static CodeMsg REQUEST_ILLEGAL = new CodeMsg(500103, "请求非法");
    public static CodeMsg ACCESS_LIMIT_REACHED = new CodeMsg(500104, "频繁访问");

    // ========== 登录模块异常：5002XX ==========
    public static CodeMsg MOBILE_EMPTY = new CodeMsg(500201, "手机号为空");
    public static CodeMsg PASSWORD_EMPTY = new CodeMsg(500202, "密码为空");
    public static CodeMsg MOBILE_ERROR = new CodeMsg(500203, "手机号格式错误");
    public static CodeMsg MOBILE_NOT_EXISTS = new CodeMsg(500204, "手机号不存在");
    public static CodeMsg PASSWORD_ERROR = new CodeMsg(500205, "密码错误");
    public static CodeMsg SESSION_ERROR = new CodeMsg(500210, "Session不存在或者已经失效");

    // ========== 订单模块异常：5003XX ==========
    public static CodeMsg ORDER_NOT_EXIST = new CodeMsg(500300, "订单信息不存在");

    // ========== 秒杀模块异常：5005XX ==========
    public static CodeMsg MIAO_SHA_OVER = new CodeMsg(500500, "秒杀库存清零");
    public static CodeMsg REPEAT_MIAO_SHA = new CodeMsg(500501, "重复秒杀");
    public static CodeMsg MIAOSHA_FAIL = new CodeMsg(500502, "秒杀失败");

    /**
     * 动态填充错误消息中的占位符
     *
     * @param args 替换 %s 的参数
     * @return 新的 CodeMsg（不影响原对象）
     */
    public CodeMsg fillArgs(Object... args) {
        int code = this.code;
        String message = String.format(this.msg, args);
        return new CodeMsg(code, message);
    }

    /** 构造函数设为 private，防止外部 new，必须使用预定义的常量 */
    private CodeMsg(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
