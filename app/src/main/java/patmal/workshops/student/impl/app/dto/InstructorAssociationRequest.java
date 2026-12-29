package patmal.workshops.student.impl.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// body of PUT /api/workshops/{id}/instructor
public record InstructorAssociationRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,50}", message = "must be 1-50 letters, digits, - or _") String instructorId) {
}
