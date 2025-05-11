package com.loancheck;

import org.apache.commons.csv.*;
import java.io.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        List<Loan> loans = new ArrayList<>();

        try {
            // Step 1: Read data from CSV
            Reader in = new FileReader("data/loan_data.csv");
            Iterable<CSVRecord> records = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .parse(in);

            for (CSVRecord record : records) {
                String loanId = record.get("Loan_ID");
                String borrowerName = record.get("Borrower_Name");
                int creditScore = Integer.parseInt(record.get("Credit_Score"));
                double loanAmount = Double.parseDouble(record.get("Loan_Amount"));
                double propertyValue = Double.parseDouble(record.get("Property_Value"));
                double dti = Double.parseDouble(record.get("DTI"));
                String loanType = record.get("Loan_Type");
                String ssn = record.get("SSN");

                Loan loan = new Loan(loanId, borrowerName, creditScore, loanAmount, propertyValue, dti, loanType, ssn);
                loans.add(loan);
            }

            System.out.println("Loaded " + loans.size() + " loan records.");
            System.out.println("Running validations...\n");

            // Step 2: Open file to write validation report
            FileWriter writer = new FileWriter("reports/validation_report.csv");
            writer.write("Loan_ID,Status,Errors\n");

            // Step 3: Validate each loan and write results
            for (Loan loan : loans) {
                List<String> errors = LoanValidator.validate(loan);
                String status = errors.isEmpty() ? "Pass" : "Fail";
                String errorMsg = String.join(" | ", errors);

                // Console Output
                System.out.println("Loan ID: " + loan.getLoanId());
                if (errors.isEmpty()) {
                    System.out.println("  ✅ Passed all checks\n");
                } else {
                    System.out.println("  ❌ Failed checks:");
                    for (String error : errors) {
                        System.out.println("   - " + error);
                    }
                    System.out.println();
                }

                // Write to CSV file
                writer.write(loan.getLoanId() + "," + status + ",\"" + errorMsg + "\"\n");
            }

            writer.close();
            System.out.println("Validation report saved to reports/validation_report.csv\n");

        } catch (Exception e) {
            System.out.println("Error reading CSV: " + e.getMessage());
        }
    }
}
