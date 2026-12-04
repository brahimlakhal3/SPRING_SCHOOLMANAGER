package ma.ensaf.school.dto;

public record YearStartResponse(
        String closedYear,
        String newYear,
        int promoted,
        int repeated,
        int graduated
) {
}
