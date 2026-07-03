package com.tencent.miaosha.domain;

import lombok.Data;
import java.util.Date;

/**
 * 秒杀用户实体 — 用 Lombok @Data 自动生成 getter/setter/toString/equals/hashCode
 */
@Data
public class MiaoshaUser {
    private Long id;
    private String nickname;
    private String password;
    private String salt;
    private String head;
    private Date registerDate;
    private Date lastLoginDate;
    private Integer loginCount;
}
