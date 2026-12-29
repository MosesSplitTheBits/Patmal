package patmal.workshops.student.impl.app.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.app.dto.*;
import patmal.workshops.student.impl.logic.exceptions.NotFoundException;
import java.net.URI;

@RestController
@RequestMapping("/api/teams")
public class TeamController {
    private final WorkshopSystem system;
    private final DtoMapper mapper;

    @Autowired
    public TeamController(WorkshopSystem system, DtoMapper mapper) {
        this.system = system;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamCreateRequest request) {
        Workshop workshop = system.getWorkshop(request.workshopId());
        if (workshop == null) throw new NotFoundException("Workshop not found: " + request.workshopId());
        Team team = system.createTeam(request.name(), workshop, request.studentIds());
        return ResponseEntity.created(URI.create("/api/teams/" + team.getId()))
                .body(mapper.toResponse(team));
    }

    @GetMapping
    public PageResponse<TeamResponse> list() {
        return PageResponse.of(system.getTeams().stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public TeamResponse get(@PathVariable Integer id) {
        Team team = system.getTeam(id);
        if (team == null) throw new NotFoundException("Team not found: " + id);
        return mapper.toResponse(team);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        system.deleteTeam(id);
    }
}
