package com.tencent.miaosha.validator;

import com.tencent.miaosha.utils.ValidatorUtil;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 手机号校验器 — @IsMobile 注解的实际校验逻辑
 *
 * 实现 ConstraintValidator<注解类型, 校验字段类型>
 *
 * initialize()：从注解中获取配置（required）
 * isValid()：执行校验逻辑
 *   - required=true → 必须非空 + 正则匹配
 *   - required=false → 空值放行，非空时正则匹配
 */
public class IsMobileValidator implements ConstraintValidator<IsMobile, String> {

    private boolean required = false;

    //从注解中获取配置-IsMobile 上层 中获取自定义的数据 (是否需要)
    @Override
    public void initialize(IsMobile constraintAnnotation) {
        required = constraintAnnotation.required();
    }

    //执行具体的校验逻辑 - 调用工具类以进行实现
    //ConstraintValidatorContext 像一个工具箱 可以实现不同问题夫人自定义返回
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (required) {
            return ValidatorUtil.isMobile(s);
        } else {
            // 非必填：空值放行，非空时校验
            if (StringUtils.isEmpty(s)) {
                return true;
            } else {
                return ValidatorUtil.isMobile(s);
            }
        }
    }
}
