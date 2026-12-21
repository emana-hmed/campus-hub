const pool = require('../config/db');

exports.getCourses = async (req, res) => {
try {
const q = req.query.q ? `%${req.query.q}%` : null;
const [rows] = q
? await pool.query('SELECT * FROM courses WHERE title LIKE ? OR code LIKE ?', [q, q])
: await pool.query('SELECT * FROM courses');
res.json({ success: true, data: rows });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getMyCourses = async (req, res) => {
try {
const userId = req.user.id;
const role = req.user.role;
let rows;
if (role === 'instructor') {
[rows] = await pool.query('SELECT * FROM courses WHERE instructor_id = ?', [userId]);
} else {
[rows] = await pool.query(
'SELECT c.* FROM courses c JOIN enrollments e ON e.course_id = c.id WHERE e.user_id = ?',
[userId]
);
}
res.json({ success: true, data: rows });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getCourseById = async (req, res) => {
try {
const [rows] = await pool.query('SELECT * FROM courses WHERE id = ?', [req.params.id]);
if (!rows.length) return res.status(404).json({ success: false, message: 'Course not found' });
res.json({ success: true, data: rows[0] });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getMaterials = async (req, res) => {
try {
const q = req.query.q ? `%${req.query.q}%` : null;
const [rows] = q
? await pool.query('SELECT * FROM materials WHERE course_id = ? AND title LIKE ?', [req.params.id, q])
: await pool.query('SELECT * FROM materials WHERE course_id = ?', [req.params.id]);
res.json({ success: true, data: rows });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.addMaterial = async (req, res) => {
try {
const courseId = req.params.id;
const userId = req.user.id;
const role = req.user.role;

const [courseRows] = await pool.query('SELECT * FROM courses WHERE id = ?', [courseId]);
if (!courseRows.length) return res.status(404).json({ success: false, message: 'Course not found' });

if (role !== 'admin' && courseRows[0].instructor_id !== userId) {
  return res.status(403).json({ success: false, message: 'Forbidden' });
}

const { title, url } = req.body;
let type = 'link', filePath = null, linkUrl = url || null;

if (req.file) {
  type = 'file';
  filePath = `/uploads/${req.file.filename}`;
  linkUrl = null;
} else if (!url) {
  return res.status(400).json({ success: false, message: 'Either file or url is required' });
}

if (!title) return res.status(400).json({ success: false, message: 'Title is required' });

const [result] = await pool.query(
  'INSERT INTO materials (course_id, title, type, file_path, url, uploaded_by) VALUES (?, ?, ?, ?, ?, ?)',
  [courseId, title, type, filePath, linkUrl, userId]
);

res.json({ success: true, data: { id: result.insertId, course_id: courseId, title, type, file_path: filePath, url: linkUrl } });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteMaterial = async (req, res) => {
try {
const materialId = req.params.id;
const [rows] = await pool.query('SELECT * FROM materials WHERE id = ?', [materialId]);
if (!rows.length) return res.status(404).json({ success: false, message: 'Material not found' });

const material = rows[0];
if (req.user.role !== 'admin' && material.uploaded_by !== req.user.id) {
  return res.status(403).json({ success: false, message: 'Forbidden' });
}

await pool.query('DELETE FROM materials WHERE id = ?', [materialId]);
res.json({ success: true, message: 'Deleted' });
} catch (e) { res.status(500).json({ success: false, message: e.message }); }
};