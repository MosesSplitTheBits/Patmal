package patmal.workshops.student.impl.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// body of POST /api/teams
public record TeamCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull Integer workshopId,
        @NotNull List<@NotNull String> studentIds) {
}
