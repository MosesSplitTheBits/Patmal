package patmal.workshops.student.impl.logic.manager;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import java.util.*;

@Component
public class StudentManager {
    private static final Logger log = LogManager.getLogger(StudentManager.class);
    private final WorkshopRepository repo;

    @Autowired
    public StudentManager(WorkshopRepository repo) {
        this.repo = repo;
    }

    public Student createStudent(String id, String name, String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            log.warn("Rejected student {}: invalid email '{}'", id, email);
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        if (repo.findStudent(id) != null) {
            log.warn("Rejected student {}: id already exists", id);
            throw new IllegalArgumentException("Student ID already exists!");
        }
        Student student = new StudentImpl(id, name, email, null);
        repo.saveStudent(student);
        log.info("Created student {} ({})", id, name);
        return student;
    }

    public Student getStudent(String id) { return repo.findStudent(id); }
    public List<Student> getStudents() { return repo.findAllStudents(); }

    public List<Student> getFreeStudents() {
        List<Student> free = new ArrayList<>();
        for (Student s : repo.findAllStudents()) {
            if (s.getTeamName() == null) free.add(s);
        }
        return free;
    }
}