package patmal.workshops.student.impl.logic.manager;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.exceptions.*;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import java.util.*;

@Component
public class TeamManager {
    private static final Logger log = LogManager.getLogger(TeamManager.class);
    private final WorkshopRepository repo;
    private final int minTeamSize;
    private final int maxTeamSize;
    private final int maxStudentsPerInstructor;

    @Autowired
    public TeamManager(WorkshopRepository repo,
                       @Value("${team.min-students:1}") int minTeamSize,
                       @Value("${team.max-students:3}") int maxTeamSize,
                       @Value("${instructor.max-students:5}") int maxStudentsPerInstructor) {
        this.repo = repo;
        this.minTeamSize = minTeamSize;
        this.maxTeamSize = maxTeamSize;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
    }

    // runs once, right after Spring builds the bean
    @PostConstruct
    void checkSettings() {
        if (minTeamSize < 1 || maxTeamSize < minTeamSize || maxStudentsPerInstructor < minTeamSize) {
            throw new IllegalStateException("Bad settings: team " + minTeamSize + ".." + maxTeamSize
                    + ", instructor max " + maxStudentsPerInstructor);
        }
        log.info("Team rules: {}-{} students per team, max {} students per instructor",
                minTeamSize, maxTeamSize, maxStudentsPerInstructor);
    }

    public Team createTeam(String name, Workshop workshop, List<String> studentIds) {
        List<String> ids = (studentIds == null) ? List.of() : studentIds;

        // NEW: team size
        if (ids.size() < minTeamSize || ids.size() > maxTeamSize) {
            log.warn("Rejected team '{}': {} students (allowed {}-{})", name, ids.size(), minTeamSize, maxTeamSize);
            throw new RuleViolationException("Team must have " + minTeamSize + "-" + maxTeamSize + " students");
        }
        // NEW: workshop needs an instructor
        if (workshop == null || workshop.getInstructor() == null) {
            log.warn("Rejected team '{}': workshop has no instructor", name);
            throw new RuleViolationException("Workshop has no instructor");
        }
        // existing rules (moved from WorkshopSystemImpl)
        Set<String> seen = new HashSet<>();
        for (String id : ids) {
            Student s = repo.findStudent(id);
            if (s == null) {
                log.warn("Rejected team '{}': student {} does not exist", name, id);
                throw new NotFoundException("Student not found: " + id);
            }
            if (!seen.add(id)) {
                log.warn("Rejected team '{}': student {} listed twice", name, id);
                throw new IllegalArgumentException("Student listed twice in team!");
            }
            if (s.getTeamName() != null) {
                log.warn("Rejected team '{}': student {} is already in a team", name, id);
                throw new ConflictException("Student is already in a team: " + id);
            }
        }
        // NEW: students per instructor, counted over all of the instructor's workshops
        Instructor instructor = workshop.getInstructor();
        int current = countStudentsOf(instructor);
        if (current + ids.size() > maxStudentsPerInstructor) {
            log.warn("Rejected team '{}': instructor {} has {} students, limit {}",
                    name, instructor.getId(), current, maxStudentsPerInstructor);
            throw new RuleViolationException("Instructor student limit reached");
        }

        // all checks passed: only now take an id and change state
        Team team = new TeamImpl(repo.nextTeamId(), name, workshop);
        for (String id : ids) {
            Student s = repo.findStudent(id);
            team.getStudents().add(s);
            ((StudentImpl) s).setTeam(team);
        }
        repo.saveTeam(team);
        log.info("Created team {} '{}' with {} students", team.getId(), name, ids.size());
        return team;
    }

    public void deleteTeam(Integer id) {
        Team team = repo.findTeam(id);
        if (team == null) throw new NotFoundException("Team not found: " + id);
        for (Student s : team.getStudents()) ((StudentImpl) s).setTeam(null);
        repo.deleteTeam(id);
        log.info("Deleted team {}", id);
    }

    private int countStudentsOf(Instructor instructor) {
        return repo.findAllTeams().stream()
                .filter(team -> team.getWorkshop().getInstructor().getId().equals(instructor.getId()))
                .mapToInt(team -> team.getStudents().size())
                .sum();
    }

    public Team getTeam(Integer id) { return repo.findTeam(id); }
    public List<Team> getTeams() { return repo.findAllTeams(); }
}