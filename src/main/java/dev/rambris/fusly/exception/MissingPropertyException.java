package dev.rambris.fusly.exception;

import lombok.Getter;

public class MissingPropertyException extends RestException {
    @Getter
    private final String propertyName;

    public MissingPropertyException(String name) {
        super("Missing property %s".formatted(name));
        this.propertyName=name;
    }
}
