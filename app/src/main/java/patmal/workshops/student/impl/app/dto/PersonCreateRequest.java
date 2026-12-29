package patmal.workshops.student.impl.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// body of POST /api/instructors and POST /api/students
public record PersonCreateRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,50}", message = "must be 1-50 letters, digits, - or _") String id,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email) {
}
