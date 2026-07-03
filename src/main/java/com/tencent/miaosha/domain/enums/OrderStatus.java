package com.tencent.miaosha.domain.enums;

import lombok.Getter;

/**
 * 订单状态枚举 — 替代魔法数字 0/1/2/3/4/5
 *
 * 现代写法优势：
 *   1. 类型安全：编译器检查，不会传错数字
 *   2. 自文档化：OrderStatus.NEW 比 0 可读性强 100 倍
 *   3. 集中管理：新增状态只需加一个枚举值
 */
@Getter
public enum OrderStatus {

    NEW(0, "新建未支付"),
    PAID(1, "已支付"),
    SHIPPED(2, "已发货"),
    RECEIVED(3, "已收货"),
    REFUNDED(4, "已退货"),
    COMPLETED(5, "完成");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /** 根据状态码获取枚举，找不到返回 NEW */
    public static OrderStatus of(int code) {
        for (OrderStatus s : values()) {
            if (s.code == code) return s;
        }
        return NEW;
    }
}
