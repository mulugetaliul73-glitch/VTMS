const express = require('express');
const router = express.Router();
const inventoryController = require('../controllers/inventory.controller');

router.get('/', inventoryController.getItems);
router.post('/', inventoryController.addItem);

module.exports = router;
