package com.loancheck;

import com.loancheck.Result.Status;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Path input = Path.of(args.length > 0 ? args[0] : "data/loan_data.csv");
        Path output = Path.of(args.length > 1 ? args[1] : "reports/validation_report.csv");
        try {
            run(input, output);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Could not process " + input + ": " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(Path input, Path output) throws IOException {
        List<Result> results;
        try (Reader reader = Files.newBufferedReader(input)) {
            results = LoanFile.check(reader);
        }
        if (output.getParent() != null) {
            Files.createDirectories(output.getParent());
        }
        try (Writer writer = Files.newBufferedWriter(output)) {
            LoanFile.writeReport(results, writer);
        }
        System.out.printf("%d rows: %d passed, %d failed, %d unreadable%nReport: %s%n",
                results.size(), count(results, Status.PASS), count(results, Status.FAIL),
                count(results, Status.UNREADABLE), output);
    }

    private static long count(List<Result> results, Status status) {
        return results.stream().filter(r -> r.status() == status).count();
    }
}
