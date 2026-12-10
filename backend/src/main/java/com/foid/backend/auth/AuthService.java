package com.foid.backend.auth;

import com.foid.backend.auth.dto.responses.AuthResponse;
import com.foid.backend.auth.dto.requests.LoginRequest;
import com.foid.backend.auth.dto.requests.RefreshRequest;
import com.foid.backend.auth.dto.requests.RegisterRequest;
import com.foid.backend.auth.token.RefreshTokenService;
import com.foid.backend.shared.error.BadRequestException;
import com.foid.backend.security.JwtService;
import com.foid.backend.users.Role;
import com.foid.backend.users.User;
import com.foid.backend.users.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Note: this class is intentionally NOT @Transactional.
 * RefreshTokenService.rotate() relies on noRollbackFor to keep its "revoke all tokens"
 * action when a reused token is detected; an outer transaction would roll that back.
 */
@Service
public class AuthService {

    private static final String EMAIL_TAKEN_MESSAGE = "Email is already registered";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtService jwtService,
                        RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException(EMAIL_TAKEN_MESSAGE);
        }

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                Role.USER
        );

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Two requests registered the same email at the same moment.
            throw new BadRequestException(EMAIL_TAKEN_MESSAGE);
        }

        return buildResponse(user, refreshTokenService.create(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalize(request.email());

        // Throws BadCredentialsException / DisabledException, which the global handler maps to 401.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        return buildResponse(user, refreshTokenService.create(user));
    }

    public AuthResponse refresh(RefreshRequest request) {
        RefreshTokenService.RotationResult result = refreshTokenService.rotate(request.refreshToken());
        User user = result.user();

        if (!user.isEnabled()) {
            refreshTokenService.revokeAllForUser(user);
            throw new BadRequestException("Account is disabled");
        }

        return buildResponse(user, result.refreshToken());
    }

    public void logout(RefreshRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    private AuthResponse buildResponse(User user, String refreshToken) {
        return AuthResponse.of(
                jwtService.generateAccessToken(user),
                refreshToken,
                jwtService.getAccessTokenExpirationSeconds(),
                new AuthResponse.UserInfo(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole().name())
        );
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}