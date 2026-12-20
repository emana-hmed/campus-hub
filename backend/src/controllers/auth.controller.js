const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const pool = require('../config/db');

exports.register = async (req, res, next) => {
  try {
    const { full_name, email, password, role, faculty } = req.body;

    if (!full_name || !email || !password || !role || !faculty) {
      return res.status(400).json({
        success: false,
        message: 'full_name, email, password, role, and faculty are required',
      });
    }

    if (!['student', 'instructor'].includes(role)) {
      return res.status(400).json({
        success: false,
        message: 'Role must be student or instructor',
      });
    }

    if (password.length < 6) {
      return res.status(400).json({
        success: false,
        message: 'Password must be at least 6 characters',
      });
    }

    const [existing] = await pool.query(
      'SELECT id FROM users WHERE email = ?',
      [email]
    );
    if (existing.length > 0) {
      return res.status(409).json({
        success: false,
        message: 'Email already exists',
      });
    }

    const [rolesRows] = await pool.query(
      'SELECT id FROM roles WHERE name = ?',
      [role]
    );
    if (rolesRows.length === 0) {
      return res.status(400).json({
        success: false,
        message: 'Invalid role',
      });
    }
    const roleId = rolesRows[0].id;

    const password_hash = await bcrypt.hash(password, 10);

    const [result] = await pool.query(
      `INSERT INTO users (full_name, email, password_hash, role_id, faculty)
       VALUES (?, ?, ?, ?, ?)`,
      [full_name, email, password_hash, roleId, faculty]
    );

    const token = jwt.sign(
      { id: result.insertId, role },
      process.env.JWT_SECRET,
      { expiresIn: '7d' }
    );

    return res.status(201).json({
      success: true,
      message: 'User registered successfully',
      data: {
        token,
        user: {
          id: result.insertId,
          full_name,
          email,
          role,
          faculty,
        },
      },
    });
  } catch (err) {
    next(err);
  }
};

exports.login = async (req, res, next) => {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({
        success: false,
        message: 'Email and password are required',
      });
    }

    const [rows] = await pool.query(
      `SELECT u.id, u.full_name, u.email, u.password_hash, r.name AS role, u.faculty
       FROM users u
       JOIN roles r ON u.role_id = r.id
       WHERE u.email = ?`,
      [email]
    );

    if (rows.length === 0) {
      return res.status(401).json({
        success: false,
        message: 'Invalid email or password',
      });
    }

    const user = rows[0];
    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      return res.status(401).json({
        success: false,
        message: 'Invalid email or password',
      });
    }

    const token = jwt.sign(
      { id: user.id, role: user.role },
      process.env.JWT_SECRET,
      { expiresIn: '7d' }
    );

    return res.json({
      success: true,
      message: 'Login successful',
      data: {
        token,
        user: {
          id: user.id,
          full_name: user.full_name,
          email: user.email,
          role: user.role,
          faculty: user.faculty,
        },
      },
    });
  } catch (err) {
    next(err);
  }
};