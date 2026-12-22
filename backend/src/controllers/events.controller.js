const pool = require('../config/db');

exports.getEvents = async (req, res) => {
  try {
    const [rows] = await pool.query(`
      SELECT e.*, 
        (SELECT COUNT(*) FROM event_rsvps r WHERE r.event_id = e.id AND r.status='going') AS going_count,
        (SELECT status FROM event_rsvps r WHERE r.event_id = e.id AND r.user_id = ?) AS my_status
      FROM events e ORDER BY e.event_date ASC
    `, [req.user.id]);
    res.json({ success: true, data: rows });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.getEventById = async (req, res) => {
  try {
    const [rows] = await pool.query(`
      SELECT e.*, 
        (SELECT COUNT(*) FROM event_rsvps r WHERE r.event_id = e.id AND r.status='going') AS going_count,
        (SELECT status FROM event_rsvps r WHERE r.event_id = e.id AND r.user_id = ?) AS my_status
      FROM events e WHERE e.id = ?
    `, [req.user.id, req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    res.json({ success: true, data: rows[0] });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.createEvent = async (req, res) => {
  try {
    const { title, description, location, event_date } = req.body;
    if (!title || !event_date) return res.status(400).json({ success: false, message: 'title & event_date required' });
    const [r] = await pool.query('INSERT INTO events (title, description, location, event_date, created_by) VALUES (?, ?, ?, ?, ?)', [title, description || null, location || null, event_date, req.user.id]);
    res.json({ success: true, data: { id: r.insertId } });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.updateEvent = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM events WHERE id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].created_by !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    const { title, description, location, event_date } = req.body;
    await pool.query('UPDATE events SET title=?, description=?, location=?, event_date=? WHERE id=?', [title ?? rows[0].title, description ?? rows[0].description, location ?? rows[0].location, event_date ?? rows[0].event_date, req.params.id]);
    res.json({ success: true, message: 'Updated' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.deleteEvent = async (req, res) => {
  try {
    const [rows] = await pool.query('SELECT * FROM events WHERE id = ?', [req.params.id]);
    if (!rows.length) return res.status(404).json({ success: false, message: 'Not found' });
    if (req.user.role !== 'admin' && rows[0].created_by !== req.user.id) return res.status(403).json({ success: false, message: 'Forbidden' });
    await pool.query('DELETE FROM events WHERE id = ?', [req.params.id]);
    res.json({ success: true, message: 'Deleted' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};

exports.rsvp = async (req, res) => {
  try {
    const { status } = req.body;
    if (!['going','not_going'].includes(status)) return res.status(400).json({ success: false, message: 'Invalid status' });
    await pool.query(`
      INSERT INTO event_rsvps (event_id, user_id, status) VALUES (?, ?, ?)
      ON DUPLICATE KEY UPDATE status = VALUES(status)
    `, [req.params.id, req.user.id, status]);
    res.json({ success: true, message: 'RSVP saved' });
  } catch (e) { res.status(500).json({ success: false, message: e.message }); }
};