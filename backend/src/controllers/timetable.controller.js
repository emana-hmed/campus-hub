const pool = require('../config/db');

exports.getTimetable = async (req, res) => {
  try {
    const u = req.user;
    let rows;
    if (u.role === 'student') {
      [rows] = await pool.query(`
        SELECT t.*, c.title AS course_title, c.code AS course_code
        FROM timetable_slots t JOIN courses c ON c.id = t.course_id
        WHERE t.course_id IN (SELECT course_id FROM enrollments WHERE user_id = ?)
        ORDER BY t.day_of_week, t.start_time
      `, [u.id]);
    } else if (u.role === 'instructor') {
      [rows] = await pool.query(`
        SELECT t.*, c.title AS course_title, c.code AS course_code
        FROM timetable_slots t JOIN courses c ON c.id = t.course_id
        WHERE c.instructor_id = ?
        ORDER BY t.day_of_week, t.start_time
      `, [u.id]);
    } else {
      [rows] = await pool.query(`
        SELECT t.*, c.title AS course_title, c.code AS course_code
        FROM timetable_slots t JOIN courses c ON c.id = t.course_id
        ORDER BY t.day_of_week, t.start_time
      `);
    }
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.addSlot = async (req, res) => {
  try {
    const { course_id, day_of_week, start_time, end_time, room } = req.body;
    const [c] = await pool.query('SELECT * FROM courses WHERE id = ?', [course_id]);
    if (!c.length) return res.status(404).json({ success: false, message: 'Course not found' });
    if (req.user.role !== 'admin' && c[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const [r] = await pool.query('INSERT INTO timetable_slots (course_id, day_of_week, start_time, end_time, room) VALUES (?, ?, ?, ?, ?)', [course_id, day_of_week, start_time, end_time, room]);
    res.json({ success: true, data: { id: r.insertId } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateSlot = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT t.*, c.instructor_id FROM timetable_slots t JOIN courses c ON c.id = t.course_id WHERE t.id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const { day_of_week, start_time, end_time, room } = req.body;
    await pool.query('UPDATE timetable_slots SET day_of_week=?, start_time=?, end_time=?, room=? WHERE id=?', [day_of_week ?? rows[0].day_of_week, start_time ?? rows[0].start_time, end_time ?? rows[0].end_time, room ?? rows[0].room, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteSlot = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT t.*, c.instructor_id FROM timetable_slots t JOIN courses c ON c.id = t.course_id WHERE t.id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].instructor_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    await pool.query('DELETE FROM timetable_slots WHERE id = ?', [req.params.id]);
    res.json({ success: true, message: 'Deleted' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};