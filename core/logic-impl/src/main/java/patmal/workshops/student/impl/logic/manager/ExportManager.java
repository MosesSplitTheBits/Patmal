package patmal.workshops.student.impl.logic.manager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.*;
import patmal.workshops.student.impl.logic.repository.WorkshopRepository;
import patmal.workshops.student.impl.model.StudentImpl;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

@Component
public class ExportManager {
    private static final Logger log = LogManager.getLogger(ExportManager.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final WorkshopRepository repo;

    @Autowired
    public ExportManager(WorkshopRepository repo) {
        this.repo = repo;
    }

    public void exportInstructors(File file) {
        ArrayNode out = mapper.createArrayNode();
        for (Instructor i : repo.findAllInstructors()) {
            ObjectNode in = person(i);
            ArrayNode ws = in.putArray("workshops");
            for (Workshop w : i.getWorkshops()) {
                ObjectNode wn = workshopDetails(w);
                ArrayNode ts = wn.putArray("teams");
                for (Team t : repo.findAllTeams()) {
                    if (t.getWorkshop() == null || !t.getWorkshop().getId().equals(w.getId())) continue;
                    ObjectNode tn = ts.addObject();
                    tn.put("id", t.getId());
                    tn.put("name", t.getName());
                    ArrayNode ss = tn.putArray("students");
                    for (Student s : t.getStudents()) ss.add(person(s));
                }
                ws.add(wn);
            }
            out.add(in);
        }
        write(file, out);
    }

    public void exportStudents(File file) {
        ArrayNode out = mapper.createArrayNode();
        for (Student s : repo.findAllStudents()) {
            ObjectNode sn = person(s);
            Team team = ((StudentImpl) s).getTeam();
            if (team == null) {
                sn.putNull("team");
            } else {
                ObjectNode tn = sn.putObject("team");
                tn.put("id", team.getId());
                tn.put("name", team.getName());
                ArrayNode ids = tn.putArray("studentIds");
                for (Student mate : team.getStudents()) ids.add(mate.getId());
                tn.set("workshop", workshopWithInstructor(team.getWorkshop()));
            }
            out.add(sn);
        }
        write(file, out);
    }

    public void exportTeams(File file) {
        ArrayNode out = mapper.createArrayNode();
        for (Team t : repo.findAllTeams()) {
            ObjectNode tn = out.addObject();
            tn.put("id", t.getId());
            tn.put("name", t.getName());
            ArrayNode ss = tn.putArray("students");
            for (Student s : t.getStudents()) ss.add(person(s));
            tn.set("workshop", workshopWithInstructor(t.getWorkshop()));
        }
        write(file, out);
    }

    // ---- Jackson helpers (unchanged) ----
    private ObjectNode person(Person p) {
        ObjectNode n = mapper.createObjectNode();
        n.put("id", p.getId());
        n.put("name", p.getName());
        n.put("email", p.getEmail());
        return n;
    }

    private ObjectNode workshopDetails(Workshop w) {
        ObjectNode n = mapper.createObjectNode();
        n.put("id", w.getId());
        n.put("name", w.getName());
        n.put("description", w.getDescription());
        return n;
    }

    private ObjectNode workshopWithInstructor(Workshop w) {
        ObjectNode n = workshopDetails(w);
        if (w.getInstructor() == null) n.putNull("instructor");
        else n.set("instructor", person(w.getInstructor()));
        return n;
    }

    private void write(File file, ArrayNode tree) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, tree);
            log.info("Wrote {}", file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}