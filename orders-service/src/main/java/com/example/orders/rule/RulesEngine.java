package com.example.orders.rule;

import java.util.List;

import com.example.orders.core.exceptions.BusinessRuleException;

/** Checks a list of rules in order. The first rule that is not met stops the request. */
public final class RulesEngine {

    private RulesEngine() {
    }

    public static <T> void check(List<BusinessRule<T>> rules, T subject) {
        for (BusinessRule<T> rule : rules) {
            if (!rule.isMet().test(subject)) {
                throw new BusinessRuleException(rule.code(), rule.message().apply(subject));
            }
        }
    }
}
