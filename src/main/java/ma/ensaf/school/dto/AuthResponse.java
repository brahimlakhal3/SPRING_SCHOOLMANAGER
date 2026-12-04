package ma.ensaf.school.dto;

import ma.ensaf.school.entity.User;

public record AuthResponse(Long id, String email, String fullName, String role) {

    public static AuthResponse from(User user) {
        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name());
    }
}
