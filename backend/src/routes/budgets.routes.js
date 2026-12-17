const express = require('express');
const router = express.Router();
const budgetController = require('../controllers/budget.controller');

router.get('/', budgetController.getBudgets);
router.post('/expenditure', budgetController.addExpenditure);

module.exports = router;
