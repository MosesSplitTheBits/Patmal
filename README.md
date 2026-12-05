# Workshop Registration – EX3 Spring Evolution

## One-time setup: install the course jars into the local Maven repository
Run from the folder that contains the 3 jars:

```
mvn install:install-file -Dfile=model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar
mvn install:install-file -Dfile=logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar
mvn install:install-file -Dfile=workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar
```

## Build
```
mvn clean install
```
Produces `app/target/workshop-cli.jar`.
The `verify` phase also runs tester 3.0 (exec-maven-plugin) against the build; if the tester fails, the build fails.

## Run
```
java -jar app/target/workshop-cli.jar
```
Starts the Spring container, writes instructors.json, students.json and teams.json to the current folder.

## Test (manually)
```
java -cp "<path-to>/workshop-tester-3.0.jar:app/target/workshop-cli.jar" patmal.workshops.main.Main
```

## Settings
`core/logic-impl/src/main/resources/application.properties`:
```
team.min-students=1
team.max-students=3
instructor.max-students=5
```

## Modules
- `core/model-impl` – model implementation (plain objects, not beans)
- `core/logic-impl` – Spring layers: facade `WorkshopSystemImpl` → managers (instructor, student, workshop, team, export) → `WorkshopRepository` (in-memory impl); `AppConfig`; bridge `patmal.workshops.student.impl.WorkshopSystemFactory`
- `app` – runnable CLI (starts the container), builds the uber jar
