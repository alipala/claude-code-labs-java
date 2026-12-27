package com.example.orders.core.exceptions;

import com.example.orders.core.enums.ErrorCode;

/** What the client asked for does not exist. */
public class ResourceNotFoundException extends OrdersException {

    public ResourceNotFoundException(ErrorCode code, String message) {
        super(code, message, null);
    }
}
