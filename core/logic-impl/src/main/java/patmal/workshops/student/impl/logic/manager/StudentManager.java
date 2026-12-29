package patmal.workshops.student.impl.logic.manager;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.exceptions.ConflictException;
import patmal.workshops.student.impl.logic.exceptions.NotFoundException;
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
            throw new ConflictException("Student ID already exists: " + id);
        }
        Student student = new StudentImpl(id, name, email, null);
        repo.saveStudent(student);
        log.info("Created student {} ({})", id, name);
        return student;
    }

    public Student updatePreferences(String studentId, List<Integer> workshopIds) {
        Student student = repo.findStudent(studentId);
        if (student == null) throw new NotFoundException("Student not found: " + studentId);

        Set<Integer> seen = new HashSet<>();
        for (Integer id : workshopIds) {
            if (!seen.add(id)) throw new IllegalArgumentException("Workshop listed twice: " + id);
            if (repo.findWorkshop(id) == null) throw new NotFoundException("Workshop not found: " + id);
        }
        // all checks passed: only now change state
        ((StudentImpl) student).setPreferredWorkshopIds(workshopIds);
        log.info("Student {} now prefers workshops {}", studentId, workshopIds);
        return student;
    }

    public List<Student> getInterestedStudents(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        for (Student s : repo.findAllStudents()) {
            if (s.getPreferredWorkshopIds().contains(workshopId)) result.add(s);
        }
        return result;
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