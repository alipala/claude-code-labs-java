package com.example.orders.core.exceptions;

import com.example.orders.core.enums.ErrorCode;

/** Another system did not answer, or answered with an error. */
public class ProviderUnavailableException extends OrdersException {

    public ProviderUnavailableException(ErrorCode code, String message, Throwable cause) {
        super(code, message, cause);
    }
}
