
package com.shopease.service;

import com.shopease.dto.UserRegisterDTO;
import com.shopease.dto.UserLoginDTO;

public interface UserService {

    String registerUser(UserRegisterDTO userRegisterDTO);
    String loginUser(UserLoginDTO userLoginDTO);

}
