package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Student;

public record StudentResponse(
        Long id,
        String fullName,
        String email,
        Long filiereId,
        String filiereName,
        int currentYear,
        String status,
        boolean forcedPass
) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getFullName(),
                student.getUser().getEmail(),
                student.getFiliere().getId(),
                student.getFiliere().getName(),
                student.getCurrentYear(),
                student.getStatus().name(),
                student.isForcedPass());
    }
}
