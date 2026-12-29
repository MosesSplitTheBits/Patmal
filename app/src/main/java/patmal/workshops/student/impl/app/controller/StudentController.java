package patmal.workshops.student.impl.app.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.app.dto.*;
import patmal.workshops.student.impl.logic.exceptions.NotFoundException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final WorkshopSystem system;
    private final DtoMapper mapper;

    @Autowired
    public StudentController(WorkshopSystem system, DtoMapper mapper) {
        this.system = system;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody PersonCreateRequest request) {
        Student student = system.createStudent(request.id(), request.name(), request.email());
        return ResponseEntity.created(URI.create("/api/students/" + student.getId()))
                .body(mapper.toResponse(student));
    }

    // free is null when the caller did not send it: all the students
    @GetMapping
    public PageResponse<StudentResponse> list(@RequestParam(required = false) Boolean free) {
        List<Student> students = system.getStudents();
        if (free != null) {
            students = students.stream().filter(s -> free == (s.getTeamName() == null)).toList();
        }
        return PageResponse.of(students.stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable String id) {
        Student student = system.getStudent(id);
        if (student == null) throw new NotFoundException("Student not found: " + id);
        return mapper.toResponse(student);
    }

    @PutMapping("/{id}/preferences")
    public StudentResponse updatePreferences(@PathVariable String id,
                                             @Valid @RequestBody PreferencesUpdateRequest request) {
        return mapper.toResponse(system.updateStudentPreferences(id, request.workshopIds()));
    }

    // bonus 8.3. The contract asks for 501 as long as it is not implemented
    @PostMapping("/import")
    public void importStudents() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "CSV import is not implemented");
    }
}
