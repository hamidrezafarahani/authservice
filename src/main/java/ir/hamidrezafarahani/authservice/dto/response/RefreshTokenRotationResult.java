package ir.hamidrezafarahani.authservice.dto.response;

import ir.hamidrezafarahani.authservice.model.User;

public record RefreshTokenRotationResult(
        User user,
        String refreshToken) {
}