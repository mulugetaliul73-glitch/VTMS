// Budget & Expenditure Calculator Service
class BudgetService {
    async calculateRemainingBudget(budgetId) {
        return { budgetId, remaining: 0 };
    }
}
module.exports = new BudgetService();
