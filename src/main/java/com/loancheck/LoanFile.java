package com.loancheck;

import com.loancheck.Result.Status;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

/** Reads loans from CSV, checks each one and writes the report. */
public final class LoanFile {

    private static final List<String> COLUMNS = List.of(
            "Loan_ID", "Credit_Score", "Loan_Amount", "Property_Value", "DTI", "Loan_Type", "SSN");

    private static final CSVFormat INPUT = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).setTrim(true).setIgnoreEmptyLines(true).build();

    private LoanFile() {
    }

    /** A bad row produces an UNREADABLE result and does not stop the rows after it. */
    public static List<Result> check(Reader input) throws IOException {
        List<Result> results = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try (CSVParser parser = INPUT.parse(input)) {
            List<String> missing = COLUMNS.stream()
                    .filter(column -> !parser.getHeaderMap().containsKey(column)).toList();
            if (!missing.isEmpty()) {
                throw new IllegalArgumentException("Missing columns: " + String.join(", ", missing));
            }
            for (CSVRecord record : parser) {
                results.add(checkRow(record, seen));
            }
        }
        return results;
    }

    private static Result checkRow(CSVRecord record, Set<String> seen) {
        long row = record.getRecordNumber();
        if (!record.isConsistent()) {
            return unreadable(row, "", "COLUMN_COUNT", "Wrong number of columns");
        }
        String id = record.get("Loan_ID");
        if (id.isEmpty()) {
            return unreadable(row, "", "LOAN_ID", "Loan ID is missing");
        }
        if (!seen.add(id)) {
            return unreadable(row, id, "DUPLICATE", "Loan ID already appeared in this file");
        }
        Loan loan;
        try {
            loan = new Loan(
                    id,
                    Integer.parseInt(record.get("Credit_Score")),
                    new BigDecimal(record.get("Loan_Amount")),
                    new BigDecimal(record.get("Property_Value")),
                    new BigDecimal(record.get("DTI")),
                    record.get("Loan_Type"),
                    !record.get("SSN").isEmpty());
        } catch (NumberFormatException e) {
            return unreadable(row, id, "NUMBER", "A numeric column is empty or not a number");
        }
        List<Rule> failures = LoanValidator.failures(loan);
        return new Result(
                row,
                id,
                failures.isEmpty() ? Status.PASS : Status.FAIL,
                failures.stream().map(Rule::code).toList(),
                failures.stream().map(Rule::message).collect(Collectors.joining("; ")));
    }

    private static Result unreadable(long row, String id, String code, String detail) {
        return new Result(row, id, Status.UNREADABLE, List.of(code), detail);
    }

    public static void writeReport(List<Result> results, Appendable output) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader("Row", "Loan_ID", "Status", "Codes", "Detail")
                .setRecordSeparator("\n").build();
        try (CSVPrinter printer = new CSVPrinter(output, format)) {
            for (Result r : results) {
                printer.printRecord(
                        r.row(), r.loanId(), r.status(), String.join("|", r.codes()), r.detail());
            }
        }
    }
}
