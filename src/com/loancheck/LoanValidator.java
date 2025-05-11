package com.loancheck;

import java.util.ArrayList;
import java.util.List;

public class LoanValidator {

    public static List<String> validate(Loan loan) {
        List<String> errors = new ArrayList<>();

        if (loan.getCreditScore() < 620) {
            errors.add("Credit score too low (< 620)");
        }

        if (loan.getLoanAmount() > 0.8 * loan.getPropertyValue()) {
            errors.add("Loan amount exceeds 80% of property value");
        }

        if (loan.getDti() > 43) {
            errors.add("DTI ratio too high (> 43%)");
        }

        if (loan.getSsn() == null || loan.getSsn().isEmpty()) {
            errors.add("Missing SSN");
        }

        return errors;
    }
}
