package com.teiyinkyou.springbootmall.dao;

import com.teiyinkyou.springbootmall.dto.UserRegisterRequest;
import com.teiyinkyou.springbootmall.model.User;

public interface UserDao {

    User getUserById(Integer userId);

    User getUserByEmail(String email);

    Integer createUser(UserRegisterRequest userRegisterRequest);
}
