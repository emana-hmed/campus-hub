const pool = require('../config/db');

exports.getAnnouncements = async (req, res) => {
  try {
    const { courseId, faculty, q } = req.query;
    const user = req.user;
    let sql = `SELECT a.*, (SELECT COUNT(*) FROM announcement_reads r WHERE r.announcement_id = a.id AND r.user_id = ?) AS is_read FROM announcements a WHERE 1=1`;
    const params = [user.id];
    if (user.role === 'student') {
      sql += ` AND ((a.course_id IS NULL AND (a.faculty IS NULL OR a.faculty = ?)) OR a.course_id IN (SELECT course_id FROM enrollments WHERE user_id = ?))`;
      params.push(user.faculty || '', user.id);
    }
    if (courseId) { sql += ` AND a.course_id = ?`; params.push(courseId); }
    if (faculty) { sql += ` AND a.faculty = ?`; params.push(faculty); }
    if (q) { sql += ` AND (a.title LIKE ? OR a.body LIKE ?)`; params.push(`%${q}%`, `%${q}%`); }
    sql += ` ORDER BY a.created_at DESC`;
    const [rows] = await pool.query(sql, params);
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getAnnouncementById = async (req, res) => {
  try {
    const [rows] = await pool.query(`SELECT a.*, (SELECT COUNT(*) FROM announcement_reads r WHERE r.announcement_id = a.id AND r.user_id = ?) AS is_read FROM announcements a WHERE a.id = ?`, [req.user.id, req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    res.json({ success: true, data: rows[0] });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.createAnnouncement = async (req, res) => {
  try {
    const { title, body, course_id, faculty } = req.body;
    if (!title || !body) return res.status(400).json({ success: false, message: 'title & body required' });
    const [result] = await pool.query('INSERT INTO announcements (title, body, author_id, course_id, faculty) VALUES (?, ?, ?, ?, ?)', [title, body, req.user.id, course_id || null, faculty || null]);
    res.json({ success: true, data: { id: result.insertId } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateAnnouncement = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM announcements WHERE id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].author_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const { title, body, course_id, faculty } = req.body;
    await pool.query('UPDATE announcements SET title=?, body=?, course_id=?, faculty=? WHERE id=?', [title ?? rows[0].title, body ?? rows[0].body, course_id ?? rows[0].course_id, faculty ?? rows[0].faculty, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteAnnouncement = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM announcements WHERE id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].author_id !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    await pool.query('DELETE FROM announcements WHERE id = ?', [req.params.id]);
    res.json({ success: true, message: 'Deleted' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.markRead = async (req, res) => {
  try {
    await pool.query('INSERT IGNORE INTO announcement_reads (announcement_id, user_id) VALUES (?, ?)', [req.params.id, req.user.id]);
    res.json({ success: true });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getUnreadCount = async (req, res) => {
  try {
    const { since } = req.query;
    const user = req.user;
    let sql = `SELECT COUNT(*) AS count FROM announcements a WHERE NOT EXISTS (SELECT 1 FROM announcement_reads r WHERE r.announcement_id = a.id AND r.user_id = ?)`;
    const params = [user.id];
    if (user.role === 'student') {
      sql += ` AND ((a.course_id IS NULL AND (a.faculty IS NULL OR a.faculty = ?)) OR a.course_id IN (SELECT course_id FROM enrollments WHERE user_id = ?))`;
      params.push(user.faculty || '', user.id);
    }
    if (since) { sql += ` AND a.created_at > ?`; params.push(since); }
    const [rows] = await pool.query(sql, params);
    res.json({ success: true, data: { count: rows[0].count } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};