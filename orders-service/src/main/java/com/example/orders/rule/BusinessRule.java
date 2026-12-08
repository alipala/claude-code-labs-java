package com.example.orders.rule;

import java.util.function.Predicate;

import com.example.orders.core.enums.ErrorCode;

/** One rule: what must be true, and the error when it is not. */
public record BusinessRule<T>(ErrorCode code, String message, Predicate<T> isMet) {
}
