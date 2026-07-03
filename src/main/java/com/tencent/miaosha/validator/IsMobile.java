package com.tencent.miaosha.validator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 手机号校验自定义注解
 *
 * JSR303 规范的自定义校验注解：
 *   1. 用 @Constraint 指定校验器类（IsMobileValidator.class）
 *   2. 使用时标注在字段上：@IsMobile
 *   3. Spring 自动调用 IsMobileValidator.isValid() 进行校验
 *
 * 校验失败的默认错误消息："手机号码格式错误"
 *
 * @Constraint(validatedBy = IsMobileValidator.class)
 *   告诉 JSR303："这个注解由 IsMobileValidator 来执行校验逻辑"
 */
//限定注解的范围 注解可以作用到哪个地方
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE,
         ElementType.CONSTRUCTOR, ElementType.PARAMETER, ElementType.TYPE_USE})
//注解的保质期 在程序运行时 依然存在
@Retention(RetentionPolicy.RUNTIME)
//要不要写进说明书 在生成api文档是 把这个标签也写进去
@Documented
//谁调用 注解 就去这个接口类里找
//@Constraint 逻辑链确定了该类是一个校验类 注解类下方会自动进行,
@Constraint(validatedBy = {IsMobileValidator.class})
public @interface IsMobile {


    //下面是注解类的特别方法 返回具体的字段 数据
    /** 是否必填（默认 true） */
    boolean required() default true;

    /** 校验失败时的错误消息 */
    String message() default "手机号码格式错误";

    /** 分组校验（JSR303 规范要求，本项目未使用） */
    Class<?>[] groups() default {};

    /** 负载信息（JSR303 规范要求，本项目未使用） */
    Class<? extends Payload>[] payload() default {};
}
