package com.tencent.miaosha.chain;

import com.tencent.miaosha.utils.CodeMsg;
import org.springframework.stereotype.Component;

/**
 * 登录校验 Handler — 检查用户是否已登录
 */
@Component
public class LoginCheckHandler implements SeckillHandler {

    @Override
    public boolean handle(SeckillContext ctx) {
        if (ctx.getUser() == null) {
            ctx.setPassed(false);
            ctx.setErrorMsg(CodeMsg.SESSION_ERROR);
            return false;
        }
        return true;
    }
}
