package patmal.workshops.student.impl.app.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

// body of PUT /api/students/{id}/preferences. An empty list is legal: it removes all the preferences
public record PreferencesUpdateRequest(
        @NotNull List<@NotNull Integer> workshopIds) {
}
