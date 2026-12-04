package ma.ensaf.school.dto;

public record YearReviewItem(
        Long studentId,
        String fullName,
        String filiereName,
        int currentYear,
        Double average,
        int gradesEntered,
        String result,
        boolean forcedPass
) {
}
