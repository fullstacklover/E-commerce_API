package com.ept.ecommerce.service;

import com.ept.ecommerce.dto.user.UserResponse;
import com.ept.ecommerce.entity.Role;

import java.util.List;
import java.util.Map;

public interface UserService {

    
    UserResponse register(Map<String, Object> rawBody);

    List<UserResponse> listAll();

    UserResponse getById(Long id);

    UserResponse create(String name, String email, String password, String role);

    UserResponse update(Long id, String name, String email, String role, String password);

    UserResponse update(Long id, String name, String email, String role, String password, boolean passwordProvided);

    void delete(Long id);

    boolean existsAdmin();

    
    UserResponse createAdminAccount(String name, String email, String password, Role role);
}
