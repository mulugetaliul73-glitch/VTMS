package com.example.tms.model;

public class BudgetItem {
    private String budgetId;
    private String fiscalYear;
    private double allocated;

    public BudgetItem() {}

    public BudgetItem(String budgetId, String fiscalYear, double allocated) {
        this.budgetId = budgetId;
        this.fiscalYear = fiscalYear;
        this.allocated = allocated;
    }

    public String getBudgetId() { return budgetId; }
    public String getFiscalYear() { return fiscalYear; }
    public double getAllocated() { return allocated; }
}
