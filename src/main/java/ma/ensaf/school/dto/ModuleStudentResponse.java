package ma.ensaf.school.dto;

public record ModuleStudentResponse(
        Long studentId,
        String fullName,
        String email,
        Double grade
) {
}
