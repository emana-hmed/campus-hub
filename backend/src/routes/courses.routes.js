const express = require('express');
const router = express.Router();
const auth = require('../middleware/auth');
const coursesController = require('../controllers/courses.controller');
const upload = require('../middleware/upload');

router.get('/', auth, coursesController.getCourses);
router.get('/mine', auth, coursesController.getMyCourses);
router.get('/:id', auth, coursesController.getCourseById);
router.get('/:id/materials', auth, coursesController.getMaterials);
router.post('/:id/materials', auth, upload.single('file'), coursesController.addMaterial);
router.delete('/materials/:id', auth, coursesController.deleteMaterial);

module.exports = router;