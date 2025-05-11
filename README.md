# Loan Quality & Automation Platform – Mortgage Data Pipeline (Java)

This project simulates post-closing mortgage loan validation using rule-based logic inspired by Fannie Mae Early Check (EC) and Freddie Mac Loan Quality Advisor (LQA). It is implemented entirely in Java using Apache Commons CSV for data parsing.

---

## 📌 Project Highlights

- 🚀 Loads loan data from CSV
- ✅ Applies key validation rules:
  - Credit score must be ≥ 620
  - Loan amount should not exceed 80% of the property value
  - Debt-to-income (DTI) ratio must be ≤ 43%
  - SSN must not be missing
- 📊 Flags failed checks and generates a validation report
- 🧾 Outputs both console messages and a CSV report

---

## 📁 Project Structure

LoanQualityAutomation/
├── data/
│ └── loan_data.csv # Input file with mortgage loan records
├── reports/
│ └── validation_report.csv # Output file with validation results
├── lib/
│ └── commons-csv-1.10.0.jar # Apache Commons CSV library
├── src/com/loancheck/
│ ├── Loan.java # Loan data model
│ ├── LoanValidator.java # Validation rules
│ └── Main.java # Main orchestrator
└── README.md # Project documentation

yaml
Copy
Edit

---

## 🛠 Technologies Used

- Java 17+
- Apache Commons CSV
- Eclipse IDE

---

## 📤 How to Run the Project

1. Open the project in Eclipse
2. Add `commons-csv-1.10.0.jar` from the `/lib` folder to your build path:
   - Right-click on the JAR → Build Path → Add to Build Path
3. Run `Main.java`
4. Output:
   - Console shows validation results
   - `reports/validation_report.csv` contains detailed results

---

## 📷 Sample Output (Console)

Loaded 3 loan records.
Running validations...

Loan ID: L001
✅ Passed all checks

Loan ID: L002
❌ Failed checks:

Credit score too low (< 620)

Loan amount exceeds 80% of property value

DTI ratio too high (> 43%)

Loan ID: L003
❌ Failed checks:

Loan amount exceeds 80% of property value

Missing SSN

Validation report saved to reports/validation_report.csv

yaml
Copy
Edit

---

## 🙋 About the Developer

👩‍💻 **Sonali Gupta**  
MS in Management Information Systems, University at Buffalo  
Experienced in Java, SQL, cloud platforms, and financial process automation

---

## 📌 License

This project is released under the MIT License.
