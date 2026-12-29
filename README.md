# Workshop Registration – EX4 Part I, Spring Boot Evolution

A REST server for workshop registration. The data is kept in memory: it is gone when the server stops.

## One-time setup: install the course jars into the local Maven repository
Run from the folder that contains the 2 jars:

```
mvn install:install-file -Dfile=model-3.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=logic-3.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

`-DgeneratePom=true` is needed: the pom inside the jars names a parent that is not available.

## Build
Needs JDK 25.

```
mvn clean install
```

Produces the server, `app/target/workshop-server.jar`, and the client, `client/target/workshop-client.jar`.

## Run the server
```
java -jar app/target/workshop-server.jar
```

The server listens on http://localhost:8080. Stop it with Ctrl+C.

With the `dev` profile it listens on port 8081:

```
java -jar app/target/workshop-server.jar --spring.profiles.active=dev
```

## Test
All of these need a running server on port 8080.

Tester 4.0:

```
java -jar workshop-tester-4.0.jar http://localhost:8080
```

Java client, performs a full scenario and prints every request and answer:

```
java -jar client/target/workshop-client.jar
```

Postman: import `postman/workshop-registration.postman_collection.json` and run the folders in order.

## Settings
`app/src/main/resources/application.properties`:

```
team.min-students=1
team.max-students=3
instructor.max-students=5
```

A setting can be changed for one run, for example `--team.max-students=2` at the end of the run command.

## Errors
Every error is returned as `application/problem+json` with a `status` and a `detail`:

- 400 – the request is not valid
- 404 – not found
- 409 – conflicts with the existing data, for example a student who is already in a team
- 422 – breaks a registration rule, for example a team that is too large

## Monitoring
- `/actuator/health`
- `/actuator/info` – application name and version
- `/actuator/metrics`

## Not implemented
- CSV import (`POST /api/students/import`, bonus) answers 501
- Paging and sorting belong to Part II: lists are returned as one page

## Modules
- `core/model-impl` – model implementation (plain objects, not beans)
- `core/logic-impl` – facade `WorkshopSystemImpl` → managers (instructor, student, workshop, team, export) → `WorkshopRepository` (in-memory implementation)
- `app` – the server: REST controllers, request and response DTOs, error handling, one-request-at-a-time filter
- `client` – a separate program that talks to the server over HTTP only
