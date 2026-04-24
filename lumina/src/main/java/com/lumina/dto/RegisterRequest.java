package com.lumina.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @NotBlank @Size(min = 3, max = 100) public String username;
    @NotBlank @Size(min = 6)            public String password;
    @NotBlank                           public String confirmPassword;
}
