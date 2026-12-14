package ir.hamidrezafarahani.authservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ir.hamidrezafarahani.authservice.dto.request.LoginRequest;
import ir.hamidrezafarahani.authservice.dto.request.RegisterRequest;
import ir.hamidrezafarahani.authservice.dto.response.AuthLoginResult;
import ir.hamidrezafarahani.authservice.dto.response.AuthResponse;
import ir.hamidrezafarahani.authservice.dto.response.LoginResponse;
import ir.hamidrezafarahani.authservice.dto.response.RefreshTokenRotationResult;
import ir.hamidrezafarahani.authservice.exception.EmailAlreadyExistsException;
import ir.hamidrezafarahani.authservice.exception.InvalidCredentialsException;
import ir.hamidrezafarahani.authservice.exception.UsernameAlreadyExistsException;
import ir.hamidrezafarahani.authservice.model.User;
import ir.hamidrezafarahani.authservice.repository.UserRepository;
import ir.hamidrezafarahani.authservice.security.JwtService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenManager refreshTokenManager;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenManager refreshTokenManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenManager = refreshTokenManager;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException();
        }

        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                "Registration successful");
    }

    @Override
    @Transactional
    public AuthLoginResult login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isEnabled()) {
            throw new InvalidCredentialsException();
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                user.getPassword());

        if (!passwordMatches) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtService.generateAccessToken(user);
        long expiresIn = jwtService.getAccessTokenExpiration();
        String refreshToken = refreshTokenManager.create(user);

        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                accessToken,
                "Bearer",
                expiresIn,
                "Login successful");

        return new AuthLoginResult(response, refreshToken);
    }

    @Override
    public AuthLoginResult refresh(String refreshToken) {

        RefreshTokenRotationResult rotationResult = refreshTokenManager.rotate(refreshToken);

        User user = rotationResult.user();

        String accessToken = jwtService.generateAccessToken(user);

        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpiration(),
                "Token refreshed successfully");

        return new AuthLoginResult(
                response,
                rotationResult.refreshToken());

    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenManager.revoke(refreshToken);
    }
}
