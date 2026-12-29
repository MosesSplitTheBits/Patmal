package patmal.workshops.student.impl.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// body of POST /api/workshops
public record WorkshopCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description) {
}
