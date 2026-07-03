package com.tencent.miaosha.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 校验工具类 — 手机号格式验证
 *
 * 正则表达式：1\\d{10}
 *   1 开头 + 10 位数字 = 11 位手机号（简化版，未覆盖所有号段）
 */
public class ValidatorUtil {

    /** 手机号正则：1开头 + 10位数字 */
    private static final Pattern mobile_pattern = Pattern.compile("1\\d{10}");

    /**
     * 校验是否为合法的手机号
     *
     * @param src 待校验的手机号字符串
     * @return true=合法, false=非法或为空
     */
    public static boolean isMobile(String src) {
        if (StringUtils.isEmpty(src)) {
            return false;
        }
        Matcher m = mobile_pattern.matcher(src);
        return m.matches();
    }

}
