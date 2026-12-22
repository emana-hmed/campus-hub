const pool = require('../config/db');

exports.getUsers = async (req, res) => {
  try { const [rows] = await pool.query('SELECT u.id, u.full_name, u.email, u.faculty, u.phone, r.name AS role FROM users u JOIN roles r ON r.id = u.role_id'); res.json({ success: true, data: rows }); }
  catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateUser = async (req, res) => {
  try {
    const { role, faculty } = req.body;
    const [roles] = await pool.query('SELECT id FROM roles WHERE name = ?', [role]);
    if (!roles.length) return res.status(400).json({ success: false, message: 'Invalid role' });
    await pool.query('UPDATE users SET role_id=?, faculty=? WHERE id=?', [roles[0].id, faculty ?? null, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteUser = async (req, res) => {
  try { await pool.query('DELETE FROM users WHERE id=?', [req.params.id]); res.json({ success: true, message: 'Deleted' }); }
  catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.createCourse = async (req, res) => {
  try {
    const { code, title, description, faculty, instructor_id } = req.body;
    const [r] = await pool.query('INSERT INTO courses (code, title, description, faculty, instructor_id) VALUES (?, ?, ?, ?, ?)', [code, title, description || null, faculty || null, instructor_id || null]);
    res.json({ success: true, data: { id: r.insertId } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateCourse = async (req, res) => {
  try {
    const { code, title, description, faculty, instructor_id } = req.body;
    await pool.query('UPDATE courses SET code=?, title=?, description=?, faculty=?, instructor_id=? WHERE id=?', [code, title, description || null, faculty || null, instructor_id || null, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteCourse = async (req, res) => {
  try { await pool.query('DELETE FROM courses WHERE id=?', [req.params.id]); res.json({ success: true, message: 'Deleted' }); }
  catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.enroll = async (req, res) => {
  try {
    const { user_id, course_id } = req.body;
    await pool.query('INSERT IGNORE INTO enrollments (user_id, course_id) VALUES (?, ?)', [user_id, course_id]);
    res.json({ success: true, message: 'Enrolled' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.removeEnrollment = async (req, res) => {
  try { await pool.query('DELETE FROM enrollments WHERE id=?', [req.params.id]); res.json({ success: true, message: 'Removed' }); }
  catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getStats = async (req, res) => {
  try {
    const [[users]] = await pool.query('SELECT COUNT(*) AS c FROM users');
    const [[courses]] = await pool.query('SELECT COUNT(*) AS c FROM courses');
    const [[enrollments]] = await pool.query('SELECT COUNT(*) AS c FROM enrollments');
    const [[announcements]] = await pool.query('SELECT COUNT(*) AS c FROM announcements');
    const [[events]] = await pool.query('SELECT COUNT(*) AS c FROM events');
    res.json({ success: true, data: { users: users.c, courses: courses.c, enrollments: enrollments.c, announcements: announcements.c, events: events.c } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};