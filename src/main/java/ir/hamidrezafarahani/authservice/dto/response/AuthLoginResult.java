package ir.hamidrezafarahani.authservice.dto.response;

public record AuthLoginResult(
        LoginResponse response,
        String refreshToken) {
}
