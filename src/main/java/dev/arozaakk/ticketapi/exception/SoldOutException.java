package dev.arozaakk.ticketapi.exception;

import dev.arozaakk.ticketapi.model.enums.ApiErrorCode;
import org.springframework.http.HttpStatus;

public class SoldOutException extends ApiException {

    public SoldOutException(String message) {
        super(ApiErrorCode.SOLD_OUT, message, HttpStatus.CONFLICT);
    }
}
