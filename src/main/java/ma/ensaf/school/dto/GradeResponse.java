package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Grade;

public record GradeResponse(
        Long id,
        Long studentId,
        Long moduleId,
        String moduleName,
        double value
) {

    public static GradeResponse from(Grade grade) {
        return new GradeResponse(
                grade.getId(),
                grade.getStudent().getId(),
                grade.getModule().getId(),
                grade.getModule().getName(),
                grade.getValue());
    }
}
