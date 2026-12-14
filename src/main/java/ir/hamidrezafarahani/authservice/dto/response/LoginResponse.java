package ir.hamidrezafarahani.authservice.dto.response;

public record LoginResponse(
        Long id,
        String username,
        String email,
        String message) {
}
