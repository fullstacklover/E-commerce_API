package com.ept.ecommerce.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;





public final class UserUpdateRequest {
    private String name;
    private String email;
    private String role;
    private String password;
    private boolean passwordProvided;

    public UserUpdateRequest() { }

    public String getName() { return name; }
    @JsonProperty("name") public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    @JsonProperty("email") public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    @JsonProperty("role") public void setRole(String role) { this.role = role; }
    public String getPassword() { return password; }
    @JsonProperty("password") public void setPassword(String password) {
        this.passwordProvided = true;
        this.password = password;
    }
    @Schema(hidden = true) public boolean isPasswordProvided() { return passwordProvided; }
}
