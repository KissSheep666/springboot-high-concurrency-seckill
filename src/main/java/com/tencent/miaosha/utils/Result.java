package com.tencent.miaosha.utils;

/**
 * 统一响应结果类（泛型）
 *
 * 所有 Controller 接口返回的数据都由此类包装：
 *   - code = 0 表示成功
 *   - code != 0 表示失败（对照 CodeMsg 中的错误码）
 *   - data 是泛型，可以是 Boolean、OrderInfo、GoodsVo 等任意类型
 *
 * JSON 返回示例：
 *   成功：{ "code": 0, "msg": "success", "data": {订单对象} }
 *   失败：{ "code": 500204, "msg": "手机号不存在", "data": null }
 *
 * @param <T> 响应数据的类型（泛型）
 */
public class Result<T> {

    private int code;
    private String msg;
    private T data;

    /** 成功时调用：code=0, msg="success" */
    private Result(T data) {
        this.code = 0;
        this.msg = "success";
        this.data = data;
    }

    /** 失败时调用：code 和 msg 从 CodeMsg 获取 */
    private Result(CodeMsg cm) {
        if (null == cm) {
            return;
        }
        this.code = cm.getCode();
        this.msg = cm.getMsg();
    }

    /** 静态工厂方法 — 成功 */
    public static <T> Result<T> success(T data) {
        return new Result<T>(data);
    }

    /** 静态工厂方法 — 失败 */
    public static <T> Result<T> error(CodeMsg cm) {
        return new Result<T>(cm);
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

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
