package com.tencent.miaosha.controller;

import com.tencent.miaosha.domain.User;
import com.tencent.miaosha.rabbitmq.MQSender;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.redis.UserKey;
import com.tencent.miaosha.service.UserService;
import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查 + 组件连通性测试（RESTful 版）
 */
@RestController
public class Hello {

    private final UserService userService;
    private final RedisService redisService;
    private final MQSender mqSender;

    public Hello(UserService userService, RedisService redisService, MQSender mqSender) {
        this.userService = userService;
        this.redisService = redisService;
        this.mqSender = mqSender;
    }

    @GetMapping("/hello")           public Result<String> hello()    { return Result.success("hello"); }
    @GetMapping("/helloError")      public Result<String> e()        { return Result.error(CodeMsg.SERVER_ERROR); }
    @GetMapping("/db/get")          public Result<User> dbGet()      { return Result.success(userService.getById(1)); }
    @GetMapping("/db/tx")           public Result<Boolean> dbTx()    { userService.tx(); return Result.success(true); }
    @GetMapping("/redis/get")       public Result<User> redisGet()   { return Result.success(redisService.getKey(UserKey.getById, "1", User.class)); }
    @GetMapping("/redis/set")       public Result<Boolean> redisSet(){ User u=new User();u.setId(19);u.setName("jerry"); redisService.setKey(UserKey.getById,"1",u); return Result.success(true); }
    @GetMapping("/mq")              public Result<Boolean> mq()      { mqSender.send("hello,world"); return Result.success(true); }
}
