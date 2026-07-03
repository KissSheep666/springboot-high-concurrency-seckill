package com.tencent.miaosha.service;

import com.tencent.miaosha.dao.MiaoshaUserDao;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.exception.GlobalException;
import com.tencent.miaosha.redis.MiaoshaUserKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.MD5Utils;
import com.tencent.miaosha.utils.UUIDUtil;
import com.tencent.miaosha.vo.LoginVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户服务（构造器注入版本）
 */
@Service
public class MiaoshaUserService {

    public static final String COOKIE_NAME_TOKEN = "token";

    private final MiaoshaUserDao miaoshaUserDao;
    private final RedisService redisService;

    public MiaoshaUserService(MiaoshaUserDao miaoshaUserDao, RedisService redisService) {
        this.miaoshaUserDao = miaoshaUserDao;
        this.redisService = redisService;
    }

    public MiaoshaUser getMiaoshaUserById(long id) {
        return miaoshaUserDao.getMiaoshaUserById(id);
    }

    public boolean login(HttpServletResponse response, LoginVo loginVo) {
        if (loginVo == null) throw new GlobalException(CodeMsg.SERVER_ERROR);
        MiaoshaUser user = getMiaoshaUserById(Long.parseLong(loginVo.getMobile()));
        if (user == null) throw new GlobalException(CodeMsg.MOBILE_NOT_EXISTS);
        String calcPass = MD5Utils.formPassToDBPass(loginVo.getPassword(), user.getSalt());
        if (!calcPass.equals(user.getPassword())) throw new GlobalException(CodeMsg.PASSWORD_ERROR);
        addCookie(response, user);
        return true;
    }

    /** Cache-Aside：Redis → DB → Redis */
    public MiaoshaUser getById(long id) {
        MiaoshaUser user = redisService.getKey(MiaoshaUserKey.getById, "" + id, MiaoshaUser.class);
        if (user != null) return user;
        user = miaoshaUserDao.getMiaoshaUserById(id);
        if (user == null) throw new GlobalException(CodeMsg.MOBILE_NOT_EXISTS);
        redisService.setKey(MiaoshaUserKey.getById, "" + id, user);
        return user;
    }

    public MiaoshaUser getByToken(HttpServletResponse response, String token) {
        if (StringUtils.isEmpty(token)) return null;
        MiaoshaUser user = redisService.getKey(MiaoshaUserKey.token, token, MiaoshaUser.class);
        if (user != null) addCookie(response, user);
        return user;
    }

    public boolean updatePassword(String token, long id, String formPass) {
        MiaoshaUser user = getById(id);
        if (user == null) throw new GlobalException(CodeMsg.MOBILE_NOT_EXISTS);
        MiaoshaUser toUpdate = new MiaoshaUser();
        toUpdate.setId(id);
        toUpdate.setPassword(MD5Utils.formPassToDBPass(formPass, user.getSalt()));
        miaoshaUserDao.update(toUpdate);
        redisService.delete(MiaoshaUserKey.getById, "" + id);
        user.setPassword(toUpdate.getPassword());
        redisService.setKey(MiaoshaUserKey.token, token, user);
        return true;
    }

    private void addCookie(HttpServletResponse response, MiaoshaUser user) {
        String token = UUIDUtil.uuid();
        redisService.setKey(MiaoshaUserKey.token, token, user);
        Cookie cookie = new Cookie(COOKIE_NAME_TOKEN, token);
        cookie.setMaxAge(MiaoshaUserKey.token.expireSeconds());
        cookie.setPath("/");
        response.addCookie(cookie);
    }
}
