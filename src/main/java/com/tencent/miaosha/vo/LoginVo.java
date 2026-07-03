package com.tencent.miaosha.vo;

import com.tencent.miaosha.validator.IsMobile;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import javax.validation.constraints.NotNull;

/** 登录请求 VO + JSR303 校验 */
@Data
public class LoginVo {
    @NotNull
    @IsMobile
    private String mobile;

    @NotNull
    @Length(min = 32)  // MD5结果是32位
    private String password;
}
