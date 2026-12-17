const express = require('express');
const router = express.Router();
const requestController = require('../controllers/request.controller');

router.get('/', requestController.getRequests);
router.post('/', requestController.createRequest);
router.post('/approve', requestController.approveRequest);

module.exports = router;
