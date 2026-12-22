const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const role = require('../middleware/role');
const ctrl = require('../controllers/admin.controller');

router.use(auth, role('admin'));

router.get('/users', ctrl.getUsers);
router.put('/users/:id', ctrl.updateUser);
router.delete('/users/:id', ctrl.deleteUser);

router.post('/courses', ctrl.createCourse);
router.put('/courses/:id', ctrl.updateCourse);
router.delete('/courses/:id', ctrl.deleteCourse);

router.post('/enrollments', ctrl.enroll);
router.delete('/enrollments/:id', ctrl.removeEnrollment);

router.get('/stats', ctrl.getStats);

module.exports = router;