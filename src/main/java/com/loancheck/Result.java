package com.loancheck;

import java.util.List;

/** The outcome for one input row. */
public record Result(long row, String loanId, Status status, List<String> codes, String detail) {

    public enum Status { PASS, FAIL, UNREADABLE }
}
