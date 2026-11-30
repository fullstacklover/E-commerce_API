package com.ecommerce.service;

import com.ecommerce.dto.auth.LoginResponse;

public interface AuthService {

    
    LoginResponse login(String email, String password);
}
