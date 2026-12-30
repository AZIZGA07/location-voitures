package com.poly.auth_service.service;

import com.poly.auth_service.dto.LoginRequest;
import com.poly.auth_service.dto.LoginResponse;
import com.poly.auth_service.dto.RegisterRequest;
import com.poly.auth_service.dto.UserDTO;

public interface IAuthService {

    UserDTO register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
