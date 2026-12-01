package com.teiyinkyou.springbootmall.service.impl;

import com.teiyinkyou.springbootmall.dao.UserDao;
import com.teiyinkyou.springbootmall.dto.UserLoginRequest;
import com.teiyinkyou.springbootmall.dto.UserRegisterRequest;
import com.teiyinkyou.springbootmall.model.User;
import com.teiyinkyou.springbootmall.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

//Service層裡可以使用大量if-else的判斷邏輯，但DAO層不行，只能和資料庫溝通，複雜判斷邏輯都是在Service層裡
@Component
public class UserServiceImpl implements UserService {

    // 制式化寫法，只有括號裡面的值要改
    private final static Logger log =  LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserDao userDao;

    @Override
    public User getUserById(Integer userId) {
        return userDao.getUserById(userId);
    }

    //處理註冊相關邏輯
    @Override
    public Integer register(UserRegisterRequest userRegisterRequest) {
        // 檢查註冊的 email
        User user = userDao.getUserByEmail(userRegisterRequest.getEmail());

        if(user != null){
            // 使用大括號表示變數，會按照括號的順序去取得後面的參數值，去替換掉前面的大括號
            log.warn("該 email {} 已經被註冊", userRegisterRequest.getEmail());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST); // 400
        }

        // 創建帳號
        return userDao.createUser(userRegisterRequest);
    }

    //檢查輸入的帳密是否一致
    @Override
    public User login(UserLoginRequest userLoginRequest) {
        User user = userDao.getUserByEmail(userLoginRequest.getEmail());

        if (user == null) {
            log.warn("該 email {} 尚未被註冊", userLoginRequest.getEmail());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        //比較字串之間的值的時候，一定要用 equals() 方法來比較
        if (user.getPassword().equals(userLoginRequest.getPassword())) {
            return user;
        } else {
            log.warn("email {} 的密碼不正確", userLoginRequest.getEmail());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
