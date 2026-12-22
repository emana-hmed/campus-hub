const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const role = require('../middleware/role');
const ctrl = require('../controllers/announcements.controller');

router.get('/', auth, ctrl.getAnnouncements);
router.get('/unread-count', auth, ctrl.getUnreadCount);
router.get('/:id', auth, ctrl.getAnnouncementById);
router.post('/', auth, role('instructor', 'admin'), ctrl.createAnnouncement);
router.put('/:id', auth, ctrl.updateAnnouncement);
router.delete('/:id', auth, ctrl.deleteAnnouncement);
router.post('/:id/read', auth, ctrl.markRead);

module.exports = router;