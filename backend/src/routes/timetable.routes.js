const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const role = require('../middleware/role');
const ctrl = require('../controllers/timetable.controller');

router.get('/', auth, ctrl.getTimetable);
router.post('/', auth, role('instructor','admin'), ctrl.addSlot);
router.put('/:id', auth, role('instructor','admin'), ctrl.updateSlot);
router.delete('/:id', auth, role('instructor','admin'), ctrl.deleteSlot);

module.exports = router;