const pool = require('../config/db');

exports.getMyGrades = async (req, res) => {
  try {
    const [rows] = await pool.query(`
      SELECT g.*, c.title AS course_title, c.code AS course_code
      FROM grades g JOIN courses c ON c.id = g.course_id
      WHERE g.student_id = ?
    `, [req.user.id]);
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getCourseGrades = async (req, res) => {
  try {
    const { courseId } = req.params;
    const [c] = await pool.query('SELECT * FROM courses WHERE id = ?', [courseId]);
    if (!c.length) return res.status(404).json({ success: false, message: 'Course not found' });
    if (req.user.role !== 'admin' && c[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });

    const [students] = await pool.query(`
      SELECT u.id, u.full_name, u.email
      FROM enrollments e JOIN users u ON u.id = e.user_id
      WHERE e.course_id = ?
    `, [courseId]);

    const [grades] = await pool.query('SELECT * FROM grades WHERE course_id = ?', [courseId]);
    res.json({ success: true, data: { students, grades } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.addGrade = async (req, res) => {
  try {
    const { student_id, course_id, title, score, max_score } = req.body;
    const [c] = await pool.query('SELECT * FROM courses WHERE id = ?', [course_id]);
    if (!c.length) return res.status(404).json({ success: false, message: 'Course not found' });
    if (req.user.role !== 'admin' && c[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const [enr] = await pool.query('SELECT * FROM enrollments WHERE user_id = ? AND course_id = ?', [student_id, course_id]);
    if (!enr.length) return res.status(400).json({ success: false, message: 'Student not enrolled' });

    const [r] = await pool.query('INSERT INTO grades (student_id, course_id, title, score, max_score, entered_by) VALUES (?, ?, ?, ?, ?, ?)', [student_id, course_id, title, score, max_score, req.user.id]);
    res.json({ success: true, data: { id: r.insertId } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateGrade = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT g.*, c.instructor_id FROM grades g JOIN courses c ON c.id = g.course_id WHERE g.id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const { title, score, max_score } = req.body;
    await pool.query('UPDATE grades SET title=?, score=?, max_score=? WHERE id=?', [title ?? rows[0].title, score ?? rows[0].score, max_score ?? rows[0].max_score, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};