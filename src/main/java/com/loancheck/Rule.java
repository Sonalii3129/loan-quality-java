package com.loancheck;

import java.util.function.Predicate;

/** A named check. {@code passes} returns true when the loan is acceptable. */
public record Rule(String code, String message, Predicate<Loan> passes) {
}
