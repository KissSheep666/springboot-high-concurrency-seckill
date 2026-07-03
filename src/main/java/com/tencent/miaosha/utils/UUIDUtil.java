package com.tencent.miaosha.utils;

import java.util.UUID;

/**
 * UUID 生成工具
 *
 * 用于生成分布式 Session 的 Token：
 *   UUID.randomUUID() 生成如 "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
 *   replace("-", "") 去掉横线 → "a1b2c3d4e5f67890abcdef1234567890"
 *
 * 为什么用 UUID 做 Token？
 *   1. 全局唯一：多台服务器同时生成也不会重复
 *   2. 不可预测：恶意用户无法猜测别人的 Token
 *   3. JDK 内置：无需引入第三方依赖
 *
 * UUID 版本：Java 的 UUID.randomUUID() 是 Version 4（随机生成）
 */
public class UUIDUtil {

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
