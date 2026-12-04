package ma.ensaf.school.dto;

public record StudentModuleGradeResponse(
        Long moduleId,
        String moduleName,
        int year,
        Double grade
) {
}
