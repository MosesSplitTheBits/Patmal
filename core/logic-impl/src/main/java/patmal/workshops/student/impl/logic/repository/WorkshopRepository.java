package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.api.model.*;
import java.util.List;

public interface WorkshopRepository {
    void saveInstructor(Instructor instructor);
    Instructor findInstructor(String id);
    List<Instructor> findAllInstructors();

    void saveStudent(Student student);
    Student findStudent(String id);
    List<Student> findAllStudents();

    int nextWorkshopId();
    void saveWorkshop(Workshop workshop);
    Workshop findWorkshop(Integer id);
    List<Workshop> findAllWorkshops();

    int nextTeamId();
    void saveTeam(Team team);
    Team findTeam(Integer id);
    List<Team> findAllTeams();
    void deleteWorkshop(Integer id);
    void deleteTeam(Integer id);
}