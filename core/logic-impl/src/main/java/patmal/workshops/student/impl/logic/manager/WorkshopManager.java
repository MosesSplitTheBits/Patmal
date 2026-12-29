package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.exceptions.*;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;
import java.util.*;

@Component
public class WorkshopManager {
    private static final Logger log = LogManager.getLogger(WorkshopManager.class);
    private final WorkshopRepository repo;
    private final TeamManager teams;

    @Autowired
    public WorkshopManager(WorkshopRepository repo, TeamManager teams) {
        this.repo = repo;
        this.teams = teams;
    }

    public Workshop createWorkshop(String name, String description) {
        Workshop workshop = new WorkshopImpl(repo.nextWorkshopId(), name, description);
        repo.saveWorkshop(workshop);
        log.info("Created workshop {} '{}'", workshop.getId(), name);
        return workshop;
    }

    public void deleteWorkshop(Integer id) {
        Workshop workshop = repo.findWorkshop(id);
        if (workshop == null) throw new NotFoundException("Workshop not found: " + id);

        // 1. its teams (deleteTeam also frees the students)
        for (Team t : repo.findAllTeams()) {
            if (t.getWorkshop().getId().equals(id)) teams.deleteTeam(t.getId());
        }
        // 2. the preferences of every student
        for (Student s : repo.findAllStudents()) {
            List<Integer> left = new ArrayList<>(s.getPreferredWorkshopIds());
            if (left.remove(id)) ((StudentImpl) s).setPreferredWorkshopIds(left);
        }
        // 3. its instructor's list
        if (workshop.getInstructor() != null) workshop.getInstructor().getWorkshops().remove(workshop);
        // 4. the workshop itself
        repo.deleteWorkshop(id);
        log.info("Deleted workshop {}", id);
    }

    public Workshop getWorkshop(Integer id) { return repo.findWorkshop(id); }
    public List<Workshop> getWorkshops() { return repo.findAllWorkshops(); }

    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        for (Team t : repo.findAllTeams()) {
            Workshop w = t.getWorkshop();
            if (w != null && w.getId().equals(workshopId)) result.addAll(t.getStudents());
        }
        return result;
    }
}