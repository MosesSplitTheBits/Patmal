package patmal.workshops.student.impl.logic.exceptions;

import patmal.workshops.student.impl.logic.exceptions.*;

public class RuleViolationException extends IllegalArgumentException {
    public RuleViolationException(String message) {
        super(message);
    }
}
