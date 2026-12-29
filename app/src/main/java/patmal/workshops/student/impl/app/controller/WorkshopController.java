package patmal.workshops.student.impl.app.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.app.dto.*;
import patmal.workshops.student.impl.logic.exceptions.NotFoundException;
import java.net.URI;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {
    private final WorkshopSystem system;
    private final DtoMapper mapper;

    @Autowired
    public WorkshopController(WorkshopSystem system, DtoMapper mapper) {
        this.system = system;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<WorkshopResponse> create(@Valid @RequestBody WorkshopCreateRequest request) {
        Workshop workshop = system.createWorkshop(request.name(), request.description());
        return ResponseEntity.created(URI.create("/api/workshops/" + workshop.getId()))
                .body(mapper.toResponse(workshop));
    }

    @GetMapping
    public PageResponse<WorkshopResponse> list() {
        return PageResponse.of(system.getWorkshops().stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public WorkshopResponse get(@PathVariable Integer id) {
        return mapper.toResponse(find(id));
    }

    @PutMapping("/{id}/instructor")
    public WorkshopResponse setInstructor(@PathVariable Integer id,
                                          @Valid @RequestBody InstructorAssociationRequest request) {
        Workshop workshop = find(id);
        Instructor instructor = system.getInstructor(request.instructorId());
        if (instructor == null) throw new NotFoundException("Instructor not found: " + request.instructorId());
        system.associateWorkshopWithInstructor(instructor, workshop);
        return mapper.toResponse(workshop);
    }

    @GetMapping("/{id}/students")
    public PageResponse<StudentResponse> students(@PathVariable Integer id) {
        find(id);   // unknown workshop -> 404, not an empty list
        return PageResponse.of(system.getStudentsOfWorkshop(id).stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{id}/interested-students")
    public PageResponse<StudentResponse> interestedStudents(@PathVariable Integer id) {
        find(id);
        return PageResponse.of(system.getStudentsInterestedInWorkshop(id).stream().map(mapper::toResponse).toList());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        system.deleteWorkshop(id);
    }

    private Workshop find(Integer id) {
        Workshop workshop = system.getWorkshop(id);
        if (workshop == null) throw new NotFoundException("Workshop not found: " + id);
        return workshop;
    }
}
