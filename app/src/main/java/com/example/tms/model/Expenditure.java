package com.example.tms.model;

public class Expenditure {
    private String expenditureId;
    private String budgetId;
    private String description;
    private double amount;
    private String expenditureDate;

    public Expenditure() {}

    public Expenditure(String expenditureId, String budgetId, String description, double amount, String expenditureDate) {
        this.expenditureId = expenditureId;
        this.budgetId = budgetId;
        this.description = description;
        this.amount = amount;
        this.expenditureDate = expenditureDate;
    }

    public String getExpenditureId() { return expenditureId; }
    public String getBudgetId() { return budgetId; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getExpenditureDate() { return expenditureDate; }
}
