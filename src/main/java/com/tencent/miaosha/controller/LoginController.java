package com.tencent.miaosha.controller;

import com.tencent.miaosha.service.MiaoshaUserService;
import com.tencent.miaosha.utils.Result;
import com.tencent.miaosha.vo.LoginVo;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 登录控制器（RESTful 版）
 */
@RestController
@RequestMapping("/login")
public class LoginController {

    private final MiaoshaUserService miaoshaUserService;

    public LoginController(MiaoshaUserService miaoshaUserService) {
        this.miaoshaUserService = miaoshaUserService;
    }

    /** POST /login → JSON */
    @PostMapping
    public Result<Boolean> doLogin(HttpServletResponse response, @Valid @RequestBody LoginVo loginVo) {
        miaoshaUserService.login(response, loginVo);
        return Result.success(true);
    }
}
