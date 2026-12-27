package com.example.orders.rule;

import java.util.function.Function;
import java.util.function.Predicate;

import com.example.orders.core.enums.ErrorCode;

/** One rule: what must be true, and the error when it is not. The message can say what exactly went wrong. */
public record BusinessRule<T>(ErrorCode code, Function<T, String> message, Predicate<T> isMet) {

    /** A rule whose message is always the same. */
    public BusinessRule(ErrorCode code, String message, Predicate<T> isMet) {
        this(code, subject -> message, isMet);
    }
}
