const express = require('express');
const router = express.Router();
const driverController = require('../controllers/driver.controller');

router.get('/', driverController.getAllDrivers);
router.post('/', driverController.createDriver);
router.get('/schedule', driverController.getSchedules);
router.post('/schedule', driverController.addSchedule);

module.exports = router;
