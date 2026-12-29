package patmal.workshops.student.impl.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "patmal.workshops.student.impl")
public class WorkshopServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkshopServerApplication.class, args);
    }
}
