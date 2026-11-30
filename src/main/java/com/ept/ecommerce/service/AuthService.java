package com.ept.ecommerce.service;

import com.ept.ecommerce.dto.auth.LoginResponse;

public interface AuthService {

    
    LoginResponse login(String email, String password);
}
