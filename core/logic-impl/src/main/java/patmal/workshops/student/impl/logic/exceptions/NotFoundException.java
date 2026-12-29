package patmal.workshops.student.impl.logic.exceptions;

import patmal.workshops.student.impl.logic.exceptions.*;

public class NotFoundException extends IllegalArgumentException {
    public NotFoundException(String message) {
        super(message);
    }
}
