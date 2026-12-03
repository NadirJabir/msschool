package et.edu.mechara.sms.controller;

import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.UserRepository;
import et.edu.mechara.sms.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        UserEntity user = users.findByUsername(request.username())
                .filter(account -> account.enabled && passwordEncoder.matches(request.password(), account.passwordHash))
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return tokens(user);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        String username;
        try {
            username = jwtService.validateRefreshToken(request.refreshToken());
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        UserEntity user = users.findByUsername(username)
                .filter(account -> account.enabled)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        return tokens(user);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse currentUser(Authentication authentication) {
        UserEntity user = users.findByUsername(authentication.getName())
                .filter(account -> account.enabled)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required"));
        return new UserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name());
    }

    private TokenResponse tokens(UserEntity user) {
        return new TokenResponse(jwtService.createAccessToken(user.username),
                jwtService.createRefreshToken(user.username), "Bearer", jwtService.accessTokenSeconds(),
                user.role.name(), user.formattedUserNumber());
    }
}
