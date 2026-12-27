# Loan Quality Checks

A Java command-line tool that reads a CSV of mortgage loans, checks each one against a set of rules and writes a report. The rules are simplified for illustration. They are not Fannie Mae or Freddie Mac guidelines, and all the data is made up.

## Checks

| Code | A loan fails when |
|---|---|
| `CREDIT_SCORE` | the score is below 620 |
| `AMOUNT` | the loan amount is zero or less |
| `PROPERTY_VALUE` | the property value is zero or less |
| `LTV` | the loan is above 80% of the property value |
| `DTI` | debt-to-income is below 0% or above 43% |
| `SSN` | no SSN was supplied |

Rows that can't be checked are marked `UNREADABLE` with a reason: `COLUMN_COUNT`, `LOAN_ID`, `DUPLICATE` or `NUMBER`.

## Run it

You need Java 17 and Maven.

```bash
mvn verify
mvn -q exec:java
mvn -q exec:java -Dexec.args="my_loans.csv my_report.csv"
```

The sample file produces this report:

```csv
Row,Loan_ID,Status,Codes,Detail
1,L001,PASS,,
2,L002,FAIL,CREDIT_SCORE|LTV|DTI,Credit score is below 620; Loan amount is above 80% of property value; Debt-to-income ratio is outside 0-43%
3,L003,FAIL,LTV|SSN,Loan amount is above 80% of property value; SSN is missing
4,L004,PASS,,
5,L005,UNREADABLE,NUMBER,A numeric column is empty or not a number
6,L001,UNREADABLE,DUPLICATE,Loan ID already appeared in this file
7,L007,FAIL,PROPERTY_VALUE,Property value must be above zero
```

## Design choices

- **One bad row doesn't stop the file.** It is reported and the rest still run. A missing column does stop the file, because every row would be wrong.
- **Money uses `BigDecimal`.** With `double`, a loan sitting exactly on the 80% limit could fail because of rounding.
- **All failures are listed.** Someone fixing a loan sees everything at once.
- **SSNs are dropped on read.** The program keeps only whether one was supplied, so a number can't reach the report.
- **Limits are tested at the boundary.** 620 passes and 619 fails; the same goes for LTV and DTI.

## Limits

The same limits apply to every loan type. Real FHA, VA and conventional programs have different ones, so per-type limits would be the next thing to add.
