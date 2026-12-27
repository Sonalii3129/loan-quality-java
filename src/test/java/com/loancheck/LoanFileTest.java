package com.loancheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.loancheck.Result.Status;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoanFileTest {

    private static final String HEADER =
            "Loan_ID,Credit_Score,Loan_Amount,Property_Value,DTI,Loan_Type,SSN\n";
    private static final String GOOD = "L9,700,100000,200000,30,FHA,000-00-0009\n";

    private static List<Result> check(String rows) throws IOException {
        return LoanFile.check(new StringReader(HEADER + rows));
    }

    @Test
    void badRowDoesNotStopLaterRows() throws IOException {
        List<Result> results = check("L1,abc,100000,200000,30,FHA,000-00-0001\nL2,700\n" + GOOD);
        assertEquals(List.of(Status.UNREADABLE, Status.UNREADABLE, Status.PASS),
                results.stream().map(Result::status).toList());
        assertEquals(List.of("NUMBER"), results.get(0).codes());
        assertEquals(List.of("COLUMN_COUNT"), results.get(1).codes());
    }

    @Test
    void secondUseOfALoanIdIsFlagged() throws IOException {
        List<Result> results = check(GOOD + GOOD);
        assertEquals(Status.PASS, results.get(0).status());
        assertEquals(List.of("DUPLICATE"), results.get(1).codes());
    }

    @Test
    void missingLoanIdIsFlagged() throws IOException {
        assertEquals(List.of("LOAN_ID"),
                check(",700,100000,200000,30,FHA,000-00-0001\n").get(0).codes());
    }

    @Test
    void missingColumnStopsTheFile() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> LoanFile.check(new StringReader("Loan_ID,DTI\nL1,30\n")));
        assertTrue(error.getMessage().contains("Credit_Score"));
    }

    @Test
    void sampleFileProducesTheReportShownInTheReadme(@TempDir Path folder) throws IOException {
        Path report = folder.resolve("out/report.csv");
        Main.run(Path.of("data/loan_data.csv"), report);
        String text = Files.readString(report);
        String readme = Files.readString(Path.of("README.md")).replace("\r\n", "\n");
        assertTrue(readme.contains(text.strip()));
        assertFalse(text.contains("000-00-"), "report must not contain SSNs");
    }
}
