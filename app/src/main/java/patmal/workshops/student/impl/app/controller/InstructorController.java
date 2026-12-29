package patmal.workshops.student.impl.app.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.app.dto.*;
import patmal.workshops.student.impl.logic.exceptions.NotFoundException;
import java.net.URI;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {
    private final WorkshopSystem system;
    private final DtoMapper mapper;

    @Autowired
    public InstructorController(WorkshopSystem system, DtoMapper mapper) {
        this.system = system;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<InstructorResponse> create(@Valid @RequestBody PersonCreateRequest request) {
        Instructor instructor = system.createInstructor(request.id(), request.name(), request.email());
        return ResponseEntity.created(URI.create("/api/instructors/" + instructor.getId()))
                .body(mapper.toResponse(instructor));
    }

    @GetMapping
    public PageResponse<InstructorResponse> list() {
        return PageResponse.of(system.getInstructors().stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public InstructorResponse get(@PathVariable String id) {
        return mapper.toResponse(find(id));
    }

    @GetMapping("/{id}/students")
    public PageResponse<StudentResponse> students(@PathVariable String id) {
        find(id);   // unknown instructor -> 404, not an empty list
        return PageResponse.of(system.getStudentsOfInstructor(id).stream().map(mapper::toResponse).toList());
    }

    private Instructor find(String id) {
        Instructor instructor = system.getInstructor(id);
        if (instructor == null) throw new NotFoundException("Instructor not found: " + id);
        return instructor;
    }
}
