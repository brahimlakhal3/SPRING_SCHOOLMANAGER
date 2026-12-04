package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Student;

public record StudentProfileResponse(
        Long id,
        String fullName,
        String email,
        Long filiereId,
        String filiereName,
        int currentYear,
        String status
) {

    public static StudentProfileResponse from(Student student) {
        return new StudentProfileResponse(
                student.getId(),
                student.getUser().getFullName(),
                student.getUser().getEmail(),
                student.getFiliere().getId(),
                student.getFiliere().getName(),
                student.getCurrentYear(),
                student.getStatus().name());
    }
}
