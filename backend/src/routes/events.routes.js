const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const role = require('../middleware/role');
const ctrl = require('../controllers/events.controller');

router.get('/', auth, ctrl.getEvents);
router.get('/:id', auth, ctrl.getEventById);
router.post('/', auth, role('instructor','admin'), ctrl.createEvent);
router.put('/:id', auth, role('instructor','admin'), ctrl.updateEvent);
router.delete('/:id', auth, role('instructor','admin'), ctrl.deleteEvent);
router.post('/:id/rsvp', auth, ctrl.rsvp);

module.exports = router;