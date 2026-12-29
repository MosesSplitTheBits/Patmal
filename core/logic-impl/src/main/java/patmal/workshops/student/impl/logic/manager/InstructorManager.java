package patmal.workshops.student.impl.logic.manager;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.exceptions.*;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;
import java.util.*;

@Component
public class InstructorManager {
    private static final Logger log = LogManager.getLogger(InstructorManager.class);
    private final WorkshopRepository repo;

    @Autowired
    public InstructorManager(WorkshopRepository repo) {
        this.repo = repo;
    }

    public Instructor createInstructor(String id, String name, String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            log.warn("Rejected instructor {}: invalid email '{}'", id, email);
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        if (repo.findInstructor(id) != null) {
            log.warn("Rejected instructor {}: id already exists", id);
            throw new ConflictException("Instructor ID already exists: " + id);
        }
        Instructor instructor = new InstructorImpl(id, name, email);
        repo.saveInstructor(instructor);
        log.info("Created instructor {} ({})", id, name);
        return instructor;
    }

    public void associateWorkshop(Instructor instructor, Workshop workshop) {
        if (workshop.getInstructor() != null) {
            throw new ConflictException("Workshop " + workshop.getId() + " already has an instructor");
        }
        instructor.getWorkshops().add(workshop);
        ((WorkshopImpl) workshop).setInstructor(instructor);
        log.info("Assigned workshop {} to instructor {}", workshop.getId(), instructor.getId());
    }

    public Instructor getInstructor(String id) { return repo.findInstructor(id); }
    public List<Instructor> getInstructors() { return repo.findAllInstructors(); }

    public List<Student> getStudentsOfInstructor(String instructorId) {
        List<Student> result = new ArrayList<>();
        for (Student s : repo.findAllStudents()) {
            Instructor i = s.getInstructor();
            if (i != null && i.getId().equals(instructorId)) result.add(s);
        }
        return result;
    }
}