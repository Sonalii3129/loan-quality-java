package com.loancheck;

import java.math.BigDecimal;

/** One loan row. Whether an SSN was supplied is kept, but never the number itself. */
public record Loan(
        String id,
        int creditScore,
        BigDecimal amount,
        BigDecimal propertyValue,
        BigDecimal dtiPercent,
        String type,
        boolean hasSsn) {
}
