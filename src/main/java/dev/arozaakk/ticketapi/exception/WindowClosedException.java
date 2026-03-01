package dev.arozaakk.ticketapi.exception;

import dev.arozaakk.ticketapi.model.enums.ApiErrorCode;
import org.springframework.http.HttpStatus;

public class WindowClosedException extends ApiException {

    public WindowClosedException(String message) {
        super(ApiErrorCode.WINDOW_CLOSED, message, HttpStatus.CONFLICT);
    }
}
