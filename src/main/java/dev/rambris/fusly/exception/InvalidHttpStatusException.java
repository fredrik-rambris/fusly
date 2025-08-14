package dev.rambris.fusly.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpStatusCodeException;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidHttpStatusException  extends HttpStatusCodeException {
    public InvalidHttpStatusException() {
        super(HttpStatus.BAD_REQUEST, "Only HTTP status codes 301 and 302 are allowed");
    }
}
