package com.teiyinkyou.springbootmall.service.impl;

import com.teiyinkyou.springbootmall.dao.UserDao;
import com.teiyinkyou.springbootmall.dto.UserRegisterRequest;
import com.teiyinkyou.springbootmall.model.User;
import com.teiyinkyou.springbootmall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Override
    public User getUserById(Integer userId) {
        return userDao.getUserById(userId);
    }

    @Override
    public Integer register(UserRegisterRequest userRegisterRequest) {
        return userDao.createUser(userRegisterRequest);
    }
}
