package patmal.workshops.student.impl.logic.repository;

import org.springframework.stereotype.Repository;
import patmal.workshops.api.model.*;
import java.util.*;

@Repository
public class InMemoryWorkshopRepository implements WorkshopRepository {

    // LinkedHashMap keeps creation order for the JSON exports
    private final Map<String, Instructor> instructors = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Workshop> workshops = new LinkedHashMap<>();
    private final Map<Integer, Team> teams = new LinkedHashMap<>();
    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    @Override public void saveInstructor(Instructor i) { instructors.put(i.getId(), i); }
    @Override public Instructor findInstructor(String id) { return instructors.get(id); }
    @Override public List<Instructor> findAllInstructors() { return new ArrayList<>(instructors.values()); }

    @Override public void saveStudent(Student s) { students.put(s.getId(), s); }
    @Override public Student findStudent(String id) { return students.get(id); }
    @Override public List<Student> findAllStudents() { return new ArrayList<>(students.values()); }

    @Override public int nextWorkshopId() { return nextWorkshopId++; }
    @Override public void saveWorkshop(Workshop w) { workshops.put(w.getId(), w); }
    @Override public Workshop findWorkshop(Integer id) { return workshops.get(id); }
    @Override public List<Workshop> findAllWorkshops() { return new ArrayList<>(workshops.values()); }

    @Override public int nextTeamId() { return nextTeamId++; }
    @Override public void saveTeam(Team t) { teams.put(t.getId(), t); }
    @Override public Team findTeam(Integer id) { return teams.get(id); }
    @Override public List<Team> findAllTeams() { return new ArrayList<>(teams.values()); }
    @Override public void deleteWorkshop(Integer id) { workshops.remove(id); }
    @Override public void deleteTeam(Integer id) { teams.remove(id); }
}