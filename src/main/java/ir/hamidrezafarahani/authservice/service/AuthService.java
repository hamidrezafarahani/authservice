package ir.hamidrezafarahani.authservice.service;

import ir.hamidrezafarahani.authservice.dto.request.RegisterRequest;
import ir.hamidrezafarahani.authservice.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

}
