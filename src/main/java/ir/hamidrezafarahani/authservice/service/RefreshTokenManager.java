package ir.hamidrezafarahani.authservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ir.hamidrezafarahani.authservice.config.JwtProperties;
import ir.hamidrezafarahani.authservice.dto.response.RefreshTokenRotationResult;
import ir.hamidrezafarahani.authservice.exception.InvalidRefreshTokenException;
import ir.hamidrezafarahani.authservice.exception.RefreshTokenReuseException;
import ir.hamidrezafarahani.authservice.model.RefreshToken;
import ir.hamidrezafarahani.authservice.model.User;
import ir.hamidrezafarahani.authservice.repository.RefreshTokenRepository;
import ir.hamidrezafarahani.authservice.security.RefreshTokenService;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenManager {

    private final RefreshTokenRepository repository;
    private final RefreshTokenService tokenService;
    private final JwtProperties properties;

    public RefreshTokenManager(
            RefreshTokenRepository repository,
            RefreshTokenService tokenService,
            JwtProperties properties) {

        this.repository = repository;
        this.tokenService = tokenService;
        this.properties = properties;
    }

    @Transactional
    public String create(User user) {

        String rawToken = tokenService.generateToken();

        RefreshToken token = new RefreshToken();

        token.setTokenHash(tokenService.hashToken(rawToken));
        token.setUser(user);
        token.setFamilyId(UUID.randomUUID());
        token.setExpiresAt(
                Instant.now().plusMillis(
                        properties.refreshTokenExpiration()));

        repository.save(token);

        return rawToken;
    }

    @Transactional
    public RefreshTokenRotationResult rotate(String rawToken) {

        String hash = tokenService.hashToken(rawToken);

        RefreshToken current = repository
                .findByTokenHashForUpdate(hash)
                .orElseThrow(InvalidRefreshTokenException::new);

        Instant now = Instant.now();

        // Detect reuse of a previously revoked token
        if (current.getRevokedAt() != null) {

            revokeFamily(current.getFamilyId(), now);

            throw new RefreshTokenReuseException();
        }

        if (!current.getExpiresAt().isAfter(now)) {
            throw new InvalidRefreshTokenException();
        }

        if (!current.getUser().isEnabled()) {
            revokeFamily(current.getFamilyId(), now);
            throw new InvalidRefreshTokenException();
        }

        String newRawToken = tokenService.generateToken();
        String newHash = tokenService.hashToken(newRawToken);

        RefreshToken replacement = new RefreshToken();

        replacement.setTokenHash(newHash);
        replacement.setUser(current.getUser());
        replacement.setFamilyId(current.getFamilyId());
        replacement.setExpiresAt(now.plusMillis(properties.refreshTokenExpiration()));

        repository.save(replacement);

        current.setRevokedAt(now);
        current.setReplacedByTokenHash(newHash);

        return new RefreshTokenRotationResult(
                current.getUser(),
                newRawToken);
    }

    @Transactional
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String tokenHash = tokenService.hashToken(rawToken);

        RefreshToken token = repository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        if (token == null || token.getRevokedAt() != null) {
            return;
        }

        token.setRevokedAt(Instant.now());

        repository.save(token);
    }

    private void revokeFamily(UUID familyId, Instant now) {
        for (RefreshToken token : repository.findAllByFamilyId(familyId)) {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(now);
            }
        }
    }

}
