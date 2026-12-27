package com.example.orders.core.exceptions;

import com.example.orders.core.enums.ErrorCode;

/** The parent of every exception of this application. GlobalExceptionHandler turns them into HTTP answers. */
public abstract class OrdersException extends RuntimeException {

    private final ErrorCode code;

    protected OrdersException(ErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}
