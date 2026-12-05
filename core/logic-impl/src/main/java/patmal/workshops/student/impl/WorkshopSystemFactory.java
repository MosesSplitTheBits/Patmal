package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.logic.config.AppConfig;

public final class WorkshopSystemFactory {

    private WorkshopSystemFactory() { }   // utility class, no instances

    public static WorkshopSystem create() {
        // a NEW container every call -> new repository -> empty, independent system
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
        return ctx.getBean(WorkshopSystem.class);
    }
}