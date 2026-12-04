package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.AuthResponse;
import ma.ensaf.school.dto.LoginRequest;
import ma.ensaf.school.dto.LoginResult;
import ma.ensaf.school.entity.User;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.UserRepository;
import ma.ensaf.school.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public LoginResult login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new LoginResult(jwtService.generateToken(user), AuthResponse.from(user));
    }

    public AuthResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return AuthResponse.from(user);
    }
}
