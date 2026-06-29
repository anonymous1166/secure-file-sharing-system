package com.varad.secure_share.service;

import com.varad.secure_share.dto.LoginRequest;
import com.varad.secure_share.dto.RegisterRequest;

public interface AuthService {

    String register(RegisterRequest request);

    String login(LoginRequest request);
}