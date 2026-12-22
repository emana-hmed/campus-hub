const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const role = require('../middleware/role');
const ctrl = require('../controllers/grades.controller');

router.get('/', auth, ctrl.getMyGrades);
router.get('/course/:courseId', auth, role('instructor','admin'), ctrl.getCourseGrades);
router.post('/', auth, role('instructor','admin'), ctrl.addGrade);
router.put('/:id', auth, role('instructor','admin'), ctrl.updateGrade);

module.exports = router;