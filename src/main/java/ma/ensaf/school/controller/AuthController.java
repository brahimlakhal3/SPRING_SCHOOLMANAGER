package ma.ensaf.school.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.ApiResponse;
import ma.ensaf.school.dto.AuthResponse;
import ma.ensaf.school.dto.LoginRequest;
import ma.ensaf.school.dto.LoginResult;
import ma.ensaf.school.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String COOKIE_NAME = "token";

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {

        LoginResult result = authService.login(request);
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(result.token(), Duration.ofDays(1)).toString());

        return ResponseEntity.ok(ApiResponse.ok(result.user(), "Login successful"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
        return ResponseEntity.ok(ApiResponse.<Void>ok(null, "Logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthResponse>> me(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                authService.me(authentication.getName()), "Current user"));
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                // Set to true in production (HTTPS).
                .secure(false)
                .maxAge(maxAge)
                .build();
    }
}
