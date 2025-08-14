package dev.rambris.fusly.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpStatusCodeException;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidCharsException extends HttpStatusCodeException {
    public InvalidCharsException() {
        super(HttpStatus.BAD_REQUEST, "Invalid characters in request");
    }
    public InvalidCharsException(String field) {
        super(HttpStatus.BAD_REQUEST, "Invalid characters in field: %s".formatted(field));
    }
}
