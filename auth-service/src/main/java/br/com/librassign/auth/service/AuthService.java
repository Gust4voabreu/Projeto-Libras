package br.com.librassign.auth.service;

import br.com.librassign.auth.dto.*;
import br.com.librassign.auth.entity.User;
import br.com.librassign.auth.exception.EmailAlreadyExistsException;
import br.com.librassign.auth.exception.InvalidCredentialsException;
import br.com.librassign.auth.exception.InvalidTokenException;
import br.com.librassign.auth.exception.UserNotFoundException;
import br.com.librassign.auth.repository.UserRepository;
import br.com.librassign.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LogEventPublisher logEventPublisher;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(User.Role.USER)
                .build();

        user = userRepository.save(user);
        logEventPublisher.publishRegister(user.getId());

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        logEventPublisher.publishLogin(user.getId(), null);

        return buildAuthResponse(user);
    }

    public TokenResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();

        if (!jwtService.isTokenValid(token) || !jwtService.isRefreshToken(token)) {
            throw new InvalidTokenException("Refresh token inválido ou expirado");
        }

        UUID userId = jwtService.extractUserId(token);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        String newAccessToken = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name()
        );

        return TokenResponse.of(newAccessToken);
    }

    public void logout(UUID userId) {
        // Em uma implementação com blacklist de tokens, invalidaríamos aqui.
        // Para o MVP, o logout é "stateless": o cliente apenas descarta os tokens.
        logEventPublisher.publishLogout(userId);
    }

    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return UserResponse.from(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail(), user.getRole().name());
        return AuthResponse.of(UserResponse.from(user), accessToken, refreshToken);
    }
}
