package com.tencent.miaosha.service;

import com.tencent.miaosha.dao.UserDao;
import com.tencent.miaosha.domain.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User getById(int id) { return userDao.getById(id); }

    public boolean tx() {
        User u = new User(); u.setId(5); u.setName("test");
        userDao.insert(u);
        return true;
    }
}
