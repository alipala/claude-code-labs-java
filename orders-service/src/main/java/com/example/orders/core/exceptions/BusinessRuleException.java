package com.example.orders.core.exceptions;

import com.example.orders.core.enums.ErrorCode;

/** A business rule does not allow what the client asked for. */
public class BusinessRuleException extends OrdersException {

    public BusinessRuleException(ErrorCode code, String message) {
        super(code, message, null);
    }
}
