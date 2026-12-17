package com.example.tms.model;

public class ExpenditureItem {
    private String expenditureId;
    private String budgetId;
    private double amount;
    private String description;

    public ExpenditureItem() {}

    public ExpenditureItem(String expenditureId, String budgetId, double amount, String description) {
        this.expenditureId = expenditureId;
        this.budgetId = budgetId;
        this.amount = amount;
        this.description = description;
    }

    public String getExpenditureId() { return expenditureId; }
    public String getBudgetId() { return budgetId; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
}
