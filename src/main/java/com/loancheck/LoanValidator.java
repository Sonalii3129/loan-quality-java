package com.loancheck;

import java.math.BigDecimal;
import java.util.List;

public final class LoanValidator {

    private static final int MIN_CREDIT_SCORE = 620;
    private static final BigDecimal MAX_LTV = new BigDecimal("0.80");
    private static final BigDecimal MAX_DTI_PERCENT = new BigDecimal("43");

    private static final List<Rule> RULES = List.of(
            new Rule("CREDIT_SCORE", "Credit score is below 620",
                    loan -> loan.creditScore() >= MIN_CREDIT_SCORE),
            new Rule("AMOUNT", "Loan amount must be above zero",
                    loan -> loan.amount().signum() > 0),
            new Rule("PROPERTY_VALUE", "Property value must be above zero",
                    loan -> loan.propertyValue().signum() > 0),
            // Skipped when the property value is invalid, so one bad value gives one failure.
            new Rule("LTV", "Loan amount is above 80% of property value",
                    loan -> loan.propertyValue().signum() <= 0
                            || loan.amount().compareTo(loan.propertyValue().multiply(MAX_LTV)) <= 0),
            new Rule("DTI", "Debt-to-income ratio is outside 0-43%",
                    loan -> loan.dtiPercent().signum() >= 0
                            && loan.dtiPercent().compareTo(MAX_DTI_PERCENT) <= 0),
            new Rule("SSN", "SSN is missing", Loan::hasSsn));

    private LoanValidator() {
    }

    /** Returns every rule the loan fails, in a fixed order. */
    public static List<Rule> failures(Loan loan) {
        return RULES.stream().filter(rule -> !rule.passes().test(loan)).toList();
    }
}
