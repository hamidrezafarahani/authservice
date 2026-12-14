package ir.hamidrezafarahani.authservice.service;

import ir.hamidrezafarahani.authservice.dto.request.LoginRequest;
import ir.hamidrezafarahani.authservice.dto.request.RegisterRequest;
import ir.hamidrezafarahani.authservice.dto.response.AuthLoginResult;
import ir.hamidrezafarahani.authservice.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthLoginResult login(LoginRequest request);

    AuthLoginResult refresh(String refreshToken);

    void logout(String refreshToken);

}
