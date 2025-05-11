package com.loancheck;

public class Loan {
	private String loanId;
    private String borrowerName;
    private int creditScore;
    private double loanAmount;
    private double propertyValue;
    private double dti;
    private String loanType;
    private String ssn;

    // Constructor
    public Loan(String loanId, String borrowerName, int creditScore, double loanAmount,
                double propertyValue, double dti, String loanType, String ssn) {
        this.loanId = loanId;
        this.borrowerName = borrowerName;
        this.creditScore = creditScore;
        this.loanAmount = loanAmount;
        this.propertyValue = propertyValue;
        this.dti = dti;
        this.loanType = loanType;
        this.ssn = ssn;
    }

    // Getters
    public String getLoanId() { return loanId; }
    public String getBorrowerName() { return borrowerName; }
    public int getCreditScore() { return creditScore; }
    public double getLoanAmount() { return loanAmount; }
    public double getPropertyValue() { return propertyValue; }
    public double getDti() { return dti; }
    public String getLoanType() { return loanType; }
    public String getSsn() { return ssn; }
}
