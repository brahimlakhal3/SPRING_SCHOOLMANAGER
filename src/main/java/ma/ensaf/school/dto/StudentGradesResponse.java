package ma.ensaf.school.dto;

import java.util.List;

public record StudentGradesResponse(
        Long studentId,
        String fullName,
        String filiereName,
        int currentYear,
        String status,
        String academicYear,
        List<StudentModuleGradeResponse> modules,
        Double average
) {
}
