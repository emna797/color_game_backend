package com.emna.demo.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String identifier; // username OU email
    private String password;
}