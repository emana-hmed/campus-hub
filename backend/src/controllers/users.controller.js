const pool = require('../config/db');

exports.getMe = async (req, res, next) => {
  try {
    const [rows] = await pool.query(
      `SELECT u.id, u.full_name, u.email, r.name AS role, u.phone, u.faculty
       FROM users u
       JOIN roles r ON u.role_id = r.id
       WHERE u.id = ?`,
      [req.user.id]
    );

    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: 'User not found',
      });
    }

    return res.json({
      success: true,
      message: 'Profile fetched successfully',
      data: rows[0],
    });
  } catch (err) {
    next(err);
  }
};

exports.updateMe = async (req, res, next) => {
  try {
    const { full_name, phone, faculty } = req.body;

    if (!full_name || !faculty) {
      return res.status(400).json({
        success: false,
        message: 'full_name and faculty are required',
      });
    }

    await pool.query(
      'UPDATE users SET full_name = ?, phone = ?, faculty = ? WHERE id = ?',
      [full_name, phone || null, faculty, req.user.id]
    );

    const [rows] = await pool.query(
      `SELECT u.id, u.full_name, u.email, r.name AS role, u.phone, u.faculty
       FROM users u
       JOIN roles r ON u.role_id = r.id
       WHERE u.id = ?`,
      [req.user.id]
    );

    return res.json({
      success: true,
      message: 'Profile updated successfully',
      data: rows[0],
    });
  } catch (err) {
    next(err);
  }
};