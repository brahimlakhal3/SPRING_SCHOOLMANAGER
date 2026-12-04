package ma.ensaf.school.dto;

import java.util.List;

public record YearReviewResponse(
        String academicYear,
        List<YearReviewItem> students
) {
}
