package patmal.workshops.student.impl.app.dto;

import java.util.List;

// teamId, teamName and instructorId are null for a free student
public record StudentResponse(String id, String name, String email,
                              Integer teamId, String teamName, String instructorId,
                              List<String> teamMateIds, List<Integer> preferredWorkshopIds) {
}
