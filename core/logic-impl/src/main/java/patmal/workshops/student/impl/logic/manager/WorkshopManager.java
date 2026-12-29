package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.exceptions.*;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.WorkshopImpl;
import java.util.*;

@Component
public class WorkshopManager {
    private static final Logger log = LogManager.getLogger(WorkshopManager.class);
    private final WorkshopRepository repo;

    @Autowired
    public WorkshopManager(WorkshopRepository repo) {
        this.repo = repo;
    }

    public Workshop createWorkshop(String name, String description) {
        Workshop workshop = new WorkshopImpl(repo.nextWorkshopId(), name, description);
        repo.saveWorkshop(workshop);
        log.info("Created workshop {} '{}'", workshop.getId(), name);
        return workshop;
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