package com.example.tms.model;

public class Budget {
    private String budgetId;
    private String fiscalYear;
    private double allocatedAmount;
    private double remainingAmount;

    public Budget() {}

    public Budget(String budgetId, String fiscalYear, double allocatedAmount, double remainingAmount) {
        this.budgetId = budgetId;
        this.fiscalYear = fiscalYear;
        this.allocatedAmount = allocatedAmount;
        this.remainingAmount = remainingAmount;
    }

    public String getBudgetId() { return budgetId; }
    public String getFiscalYear() { return fiscalYear; }
    public double getAllocatedAmount() { return allocatedAmount; }
    public double getRemainingAmount() { return remainingAmount; }
}
