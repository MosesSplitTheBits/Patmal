package patmal.workshops.student.impl.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import patmal.workshops.api.logic.WorkshopSystem;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

@RestController
@RequestMapping(value = "/api/export", produces = MediaType.APPLICATION_JSON_VALUE)
public class ExportController {
    private final WorkshopSystem system;

    @Autowired
    public ExportController(WorkshopSystem system) {
        this.system = system;
    }

    @GetMapping("/instructors")
    public byte[] instructors() throws IOException {
        return export(system::exportInstructorsDataToJson);
    }

    @GetMapping("/students")
    public byte[] students() throws IOException {
        return export(system::exportStudentsDataToJson);
    }

    @GetMapping("/teams")
    public byte[] teams() throws IOException {
        return export(system::exportTeamsDataToJson);
    }

    // the Java API writes to a file: use a temporary one, send its bytes, delete it
    private byte[] export(Consumer<File> exporter) throws IOException {
        Path file = Files.createTempFile("export", ".json");
        try {
            exporter.accept(file.toFile());
            return Files.readAllBytes(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
