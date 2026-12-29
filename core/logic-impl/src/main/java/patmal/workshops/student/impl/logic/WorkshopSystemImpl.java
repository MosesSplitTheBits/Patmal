package patmal.workshops.student.impl.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.manager.*;
import java.io.File;
import java.util.List;

@Component
public class WorkshopSystemImpl implements WorkshopSystem {

    private final InstructorManager instructors;
    private final StudentManager students;
    private final WorkshopManager workshops;
    private final TeamManager teams;
    private final ExportManager export;

    @Autowired
    public WorkshopSystemImpl(InstructorManager instructors, StudentManager students,
                              WorkshopManager workshops, TeamManager teams, ExportManager export) {
        this.instructors = instructors;
        this.students = students;
        this.workshops = workshops;
        this.teams = teams;
        this.export = export;
    }

    // ---- instructors ----
    @Override public Instructor createInstructor(String id, String name, String email) { return instructors.createInstructor(id, name, email); }
    @Override public Instructor getInstructor(String id) { return instructors.getInstructor(id); }
    @Override public List<Instructor> getInstructors() { return instructors.getInstructors(); }
    @Override public void associateWorkshopWithInstructor(Instructor i, Workshop w) { instructors.associateWorkshop(i, w); }
    @Override public List<Student> getStudentsOfInstructor(String id) { return instructors.getStudentsOfInstructor(id); }

    // ---- students ----
    @Override public Student createStudent(String id, String name, String email) { return students.createStudent(id, name, email); }
    @Override public Student getStudent(String id) { return students.getStudent(id); }
    @Override public List<Student> getStudents() { return students.getStudents(); }
    @Override public List<Student> getFreeStudents() { return students.getFreeStudents(); }
    @Override public Student updateStudentPreferences(String id, List<Integer> workshopIds) { return students.updatePreferences(id, workshopIds); }
    @Override public List<Student> getStudentsInterestedInWorkshop(Integer id) { return students.getInterestedStudents(id); }

    // ---- workshops ----
    @Override public Workshop createWorkshop(String name, String description) { return workshops.createWorkshop(name, description); }
    @Override public Workshop getWorkshop(Integer id) { return workshops.getWorkshop(id); }
    @Override public List<Workshop> getWorkshops() { return workshops.getWorkshops(); }
    @Override public List<Student> getStudentsOfWorkshop(Integer id) { return workshops.getStudentsOfWorkshop(id); }
    @Override public void deleteWorkshop(Integer id) { workshops.deleteWorkshop(id); }

    // ---- teams ----
    @Override public Team createTeam(String name, Workshop w, List<String> ids) { return teams.createTeam(name, w, ids); }
    @Override public Team getTeam(Integer id) { return teams.getTeam(id); }
    @Override public List<Team> getTeams() { return teams.getTeams(); }
    @Override public void deleteTeam(Integer id) { teams.deleteTeam(id); }

    // ---- export ----
    @Override public void exportInstructorsDataToJson(File f) { export.exportInstructors(f); }
    @Override public void exportStudentsDataToJson(File f) { export.exportStudents(f); }
    @Override public void exportTeamsDataToJson(File f) { export.exportTeams(f); }
}