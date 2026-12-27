package com.loancheck;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoanValidatorTest {

    private static List<String> codes(int score, String amount, String value, String dti, boolean ssn) {
        Loan loan = new Loan("L1", score, new BigDecimal(amount), new BigDecimal(value),
                new BigDecimal(dti), "Conv", ssn);
        return LoanValidator.failures(loan).stream().map(Rule::code).toList();
    }

    @Test
    void loanExactlyOnEveryLimitPasses() {
        assertEquals(List.of(), codes(620, "200000", "250000", "43", true));
    }

    @ParameterizedTest
    @CsvSource({
        "619, 200000,    250000, 43,    true,  CREDIT_SCORE",
        "620, 200000.01, 250000, 43,    true,  LTV",
        "620, 200000,    250000, 43.01, true,  DTI",
        "620, 200000,    250000, -1,    true,  DTI",
        "620, 0,         250000, 43,    true,  AMOUNT",
        "620, 200000,    0,      43,    true,  PROPERTY_VALUE",
        "620, 200000,    250000, 43,    false, SSN"
    })
    void eachRuleFailsOnItsOwn(int score, String amount, String value, String dti, boolean ssn,
            String expected) {
        assertEquals(List.of(expected), codes(score, amount, value, dti, ssn));
    }

    @Test
    void everyFailureIsReported() {
        assertEquals(List.of("CREDIT_SCORE", "LTV", "DTI", "SSN"),
                codes(500, "300000", "300000", "60", false));
    }
}
