package dev.arozaakk.ticketapi.exception;

import dev.arozaakk.ticketapi.model.enums.ApiErrorCode;
import org.springframework.http.HttpStatus;

public class DuplicateRequestException extends ApiException {

    public DuplicateRequestException(String message) {
        super(ApiErrorCode.DUPLICATE_REQUEST, message, HttpStatus.CONFLICT);
    }
}
