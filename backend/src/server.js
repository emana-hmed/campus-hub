require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');
const pool = require('./config/db');
const errorHandler = require('./middleware/errorhandler');

const app = express();

app.use(cors());
app.use(express.json());
app.use('/uploads', express.static(path.join(__dirname, '../uploads')));

app.get('/', (req, res) => {
res.json({ success: true, message: 'Campus Hub API running' });
});
app.use('/auth', require('./routes/auth.routes'));
app.use('/users', require('./routes/users.routes'));
app.use('/courses', require('./routes/courses.routes'));
// 404 for unknown routes
app.use((req, res) => {
res.status(404).json({ success: false, message: 'Route not found' });
});

app.use(errorHandler);

const PORT = process.env.PORT || 3000;

pool.query('SELECT 1')
.then(() => console.log('DB connected'))
.catch((err) => console.log('DB error:', err.message));

app.listen(PORT, '0.0.0.0', () => {
console.log(`Server running on port ${PORT}`);
});