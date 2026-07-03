package com.tencent.miaosha.utils;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * MD5 加密工具 — 两次 MD5 加盐
 *
 * 为什么分两步？（面试重点）
 *
 * 第一次 MD5（前端 → 后端，固定盐 "1a2b3c4d"）：
 *   用户输入明文密码 → 浏览器 JS 执行 md5(salt + 明文) → 传输到后端
 *   目的：防止 HTTP 明文传输导致密码被网络抓包截获。
 *   即使攻击者截到请求，拿到的也是 MD5 密文，不是用户原始密码。
 *
 * 第二次 MD5（后端 → 数据库，随机盐，每个用户不同）：
 *   后端拿到 formPass → md5(用户随机盐 + formPass) → 存入数据库
 *   目的：防止数据库泄漏后被彩虹表反推。
 *   每个用户有独立随机盐，即使两个用户密码相同，数据库存储的密文也不同。
 *
 * 固定盐 vs 随机盐：
 *   固定盐（"1a2b3c4d"）：写在代码中，前端和后端都知道
 *   随机盐（每个用户不同）：存在 miaosha_user.salt 字段中
 */
public class MD5Utils {

    /** 固定盐，前端 MD5 和后端第二次 MD5 时使用 */
    private static final String salt = "1a2b3c4d";

    /**
     * 基础 MD5 计算
     * 使用 Apache Commons Codec 的 DigestUtils.md5Hex()
     */
    public static String md5(String src) {
        return DigestUtils.md5Hex(src);
    }

    /**
     * 第一次加密：明文密码 → 表单密码
     *
     * 在前端（浏览器 JS）执行：
     *   md5("1" + "a" + "b" + "c" + "d" 中取 1a2b3c4d[index] + 明文密码)
     *   实际效果：md5("1a3c4b" + 明文密码)
     *
     * 注意：salt.charAt(index) 只是取固定字符串中的某个字符来打乱顺序
     */
    public static String inputPassToFormPass(String inputPass) {
        String str = "" + salt.charAt(0) + salt.charAt(2) + inputPass + salt.charAt(5) + salt.charAt(4);
        return md5(str);
    }

    /**
     * 第二次加密：表单密码 → 数据库密码
     *
     * 在后端执行：
     *   md5(saltDB.charAt(0) + saltDB.charAt(2) + formPass + saltDB.charAt(5) + saltDB.charAt(4))
     *
     * @param fromPass   前端传来的表单密码（已经过一次 MD5）
     * @param salt       该用户在数据库中的随机盐（每个用户不同）
     */
    public static String formPassToDBPass(String fromPass, String salt) {
        String str = "" + salt.charAt(0) + salt.charAt(2) + fromPass + salt.charAt(5) + salt.charAt(4);
        return md5(str);
    }

    /**
     * 完整流程：明文 → 数据库密文（一步到位，仅在 main 方法中测试用）
     */
    public static String inputPassToDbPass(String input, String saltDB) {
        String formPass = inputPassToFormPass(input);
        String dbPass = formPassToDBPass(formPass, saltDB);
        return dbPass;
    }

    public static void main(String[] args) {
        // 测试：明文 "123456" → 两次 MD5
        System.out.println(inputPassToFormPass("123456"));
        System.out.println(formPassToDBPass(inputPassToFormPass("123456"), "1a2b3c4d"));
        System.out.println(inputPassToDbPass("123456", "1a2b3c4d"));
    }
}
