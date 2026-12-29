package patmal.workshops.student.impl.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException, InterruptedException {
        ApiClient api = new ApiClient(args.length > 0 ? args[0] : "http://localhost:8080");

        // different ids in every run, so the client can run again on the same server
        String run = "c" + System.currentTimeMillis();
        String dana = run + "-dana", avi = run + "-avi", noa = run + "-noa", gil = run + "-gil";

        step("1. Create an instructor, two workshops and three students");
        api.post("/api/instructors", person(dana, "Dana Levi"));
        int java = api.post("/api/workshops", Map.of("name", "Java", "description", "Intro to Java")).get("id").asInt();
        int maven = api.post("/api/workshops", Map.of("name", "Maven")).get("id").asInt();
        api.post("/api/students", person(avi, "Avi Cohen"));
        api.post("/api/students", person(noa, "Noa Bar"));
        api.post("/api/students", person(gil, "Gil Tal"));

        step("2. Make the instructor the teacher of both workshops");
        api.put("/api/workshops/" + java + "/instructor", Map.of("instructorId", dana));
        api.put("/api/workshops/" + maven + "/instructor", Map.of("instructorId", dana));

        step("3. Create a team of two students in the first workshop");
        int team = api.post("/api/teams", team("Team A", java, avi, noa)).get("id").asInt();

        step("4. Set the preferences of the third student, list the interested students");
        api.put("/api/students/" + gil + "/preferences", Map.of("workshopIds", List.of(java, maven)));
        api.get("/api/workshops/" + maven + "/interested-students");

        step("5. Read the team, a student and the free students");
        api.get("/api/teams/" + team);
        api.get("/api/students/" + avi);
        api.get("/api/students?free=true");

        step("6. Provoke an error: a second team with a student that is already in a team");
        JsonNode problem = api.post("/api/teams", team("Team B", maven, avi));
        System.out.println("  status: " + problem.get("status").asInt());
        System.out.println("  detail: " + problem.get("detail").asText());

        step("7. Delete the team: its students are free");
        api.delete("/api/teams/" + team);
        for (String id : List.of(avi, noa)) {
            JsonNode student = api.get("/api/students/" + id);
            System.out.println("  " + student.get("name").asText() + " is free: " + student.get("teamId").isNull());
        }
    }

    private static Map<String, Object> person(String id, String name) {
        return Map.of("id", id, "name", name, "email", id + "@uni.ac.il");
    }

    private static Map<String, Object> team(String name, int workshopId, String... studentIds) {
        return Map.of("name", name, "workshopId", workshopId, "studentIds", List.of(studentIds));
    }

    private static void step(String title) {
        System.out.println();
        System.out.println(title);
    }
}
