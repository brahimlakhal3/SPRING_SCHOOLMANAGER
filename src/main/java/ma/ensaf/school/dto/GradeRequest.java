package ma.ensaf.school.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record GradeRequest(
        @NotNull(message = "Student is required")
        Long studentId,

        @NotNull(message = "Module is required")
        Long moduleId,

        @NotNull(message = "Grade is required")
        @DecimalMin(value = "0.0", message = "Grade must be between 0 and 20")
        @DecimalMax(value = "20.0", message = "Grade must be between 0 and 20")
        Double value
) {
}
