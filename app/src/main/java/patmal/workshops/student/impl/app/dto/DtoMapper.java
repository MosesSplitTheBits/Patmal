package patmal.workshops.student.impl.app.dto;

import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.model.StudentImpl;

// model object -> response DTO. Objects refer to each other by id only
@Component
public class DtoMapper {

    public InstructorResponse toResponse(Instructor i) {
        return new InstructorResponse(i.getId(), i.getName(), i.getEmail(),
                i.getWorkshops().stream().map(Workshop::getId).toList());
    }

    public WorkshopResponse toResponse(Workshop w) {
        Instructor i = w.getInstructor();
        return new WorkshopResponse(w.getId(), w.getName(), w.getDescription(), i == null ? null : i.getId());
    }

    public StudentResponse toResponse(Student s) {
        Team team = ((StudentImpl) s).getTeam();
        Instructor i = s.getInstructor();
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(),
                team == null ? null : team.getId(),
                s.getTeamName(),
                i == null ? null : i.getId(),
                s.getTeamMates().stream().map(Student::getId).toList(),
                s.getPreferredWorkshopIds());
    }

    public TeamResponse toResponse(Team t) {
        return new TeamResponse(t.getId(), t.getName(), t.getWorkshop().getId(),
                t.getStudents().stream().map(Student::getId).toList());
    }
}
