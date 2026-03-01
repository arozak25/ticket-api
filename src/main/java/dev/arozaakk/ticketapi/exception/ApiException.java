package dev.arozaakk.ticketapi.exception;

import dev.arozaakk.ticketapi.model.enums.ApiErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException {

    private final ApiErrorCode errorCode;
    private final HttpStatus httpStatus;

    public ApiException(ApiErrorCode errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
