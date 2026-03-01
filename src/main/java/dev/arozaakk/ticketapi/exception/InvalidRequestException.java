package dev.arozaakk.ticketapi.exception;

import dev.arozaakk.ticketapi.model.enums.ApiErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidRequestException extends ApiException {

    public InvalidRequestException(String message) {
        super(ApiErrorCode.INVALID_REQUEST, message, HttpStatus.BAD_REQUEST);
    }
}
