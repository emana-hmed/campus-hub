const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const usersController = require('../controllers/users.controller');

router.get('/me', auth, usersController.getMe);
router.put('/me', auth, usersController.updateMe);

module.exports = router;