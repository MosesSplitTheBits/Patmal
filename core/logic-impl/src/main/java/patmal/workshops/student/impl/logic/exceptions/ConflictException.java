package patmal.workshops.student.impl.logic.exceptions;

import patmal.workshops.student.impl.logic.exceptions.*;

public class ConflictException extends IllegalArgumentException {
    public ConflictException(String message) {
        super(message);
    }
}
