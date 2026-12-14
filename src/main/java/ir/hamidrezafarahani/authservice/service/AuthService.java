package ir.hamidrezafarahani.authservice.service;

import ir.hamidrezafarahani.authservice.dto.request.LoginRequest;
import ir.hamidrezafarahani.authservice.dto.request.RegisterRequest;
import ir.hamidrezafarahani.authservice.dto.response.AuthResponse;
import ir.hamidrezafarahani.authservice.dto.response.LoginResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

}
