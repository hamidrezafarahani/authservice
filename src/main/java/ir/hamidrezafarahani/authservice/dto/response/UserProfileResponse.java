package ir.hamidrezafarahani.authservice.dto.response;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        boolean enabled) {
}
