package com.teiyinkyou.springbootmall.service;

import com.teiyinkyou.springbootmall.dto.UserLoginRequest;
import com.teiyinkyou.springbootmall.dto.UserRegisterRequest;
import com.teiyinkyou.springbootmall.model.User;

public interface UserService {

    User getUserById(Integer userId);

    Integer register(UserRegisterRequest userRegisterRequest);

    User login(UserLoginRequest userLoginRequest);
}
