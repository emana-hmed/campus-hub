USE campus_hub;

-- Courses
INSERT INTO courses (code, title, description, faculty, instructor_id) VALUES
('CS101', 'Intro to Programming', 'Basics of programming using Java', 'Computer Science',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
('CS201', 'Data Structures', 'Lists, stacks, queues, trees and graphs', 'Computer Science',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
('BA101', 'Principles of Management', 'Introduction to management concepts', 'Business',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com')),
('BA201', 'Marketing', 'Marketing basics and consumer behavior', 'Business',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com'));

-- Enrollments (each student in 3 courses)
INSERT INTO enrollments (user_id, course_id) VALUES
((SELECT id FROM users WHERE email = 'student1@campus.com'), (SELECT id FROM courses WHERE code = 'CS101')),
((SELECT id FROM users WHERE email = 'student1@campus.com'), (SELECT id FROM courses WHERE code = 'CS201')),
((SELECT id FROM users WHERE email = 'student1@campus.com'), (SELECT id FROM courses WHERE code = 'BA101')),
((SELECT id FROM users WHERE email = 'student2@campus.com'), (SELECT id FROM courses WHERE code = 'CS101')),
((SELECT id FROM users WHERE email = 'student2@campus.com'), (SELECT id FROM courses WHERE code = 'BA101')),
((SELECT id FROM users WHERE email = 'student2@campus.com'), (SELECT id FROM courses WHERE code = 'BA201'));

-- Timetable slots (day_of_week: 0=Sunday ... 6=Saturday)
INSERT INTO timetable_slots (course_id, day_of_week, start_time, end_time, room) VALUES
((SELECT id FROM courses WHERE code = 'CS101'), 0, '09:00:00', '10:30:00', 'A101'),
((SELECT id FROM courses WHERE code = 'CS101'), 2, '09:00:00', '10:30:00', 'A101'),
((SELECT id FROM courses WHERE code = 'CS101'), 4, '11:00:00', '12:30:00', 'Lab1'),
((SELECT id FROM courses WHERE code = 'CS201'), 1, '10:00:00', '11:30:00', 'A102'),
((SELECT id FROM courses WHERE code = 'CS201'), 3, '10:00:00', '11:30:00', 'A102'),
((SELECT id FROM courses WHERE code = 'BA101'), 0, '12:00:00', '13:30:00', 'B201'),
((SELECT id FROM courses WHERE code = 'BA101'), 2, '12:00:00', '13:30:00', 'B201'),
((SELECT id FROM courses WHERE code = 'BA101'), 4, '09:00:00', '10:30:00', 'B202'),
((SELECT id FROM courses WHERE code = 'BA201'), 1, '13:00:00', '14:30:00', 'B203'),
((SELECT id FROM courses WHERE code = 'BA201'), 3, '13:00:00', '14:30:00', 'B203');

-- Announcements (2 general by faculty, 2 tied to a course)
INSERT INTO announcements (title, body, author_id, course_id, faculty) VALUES
('Welcome Computer Science students', 'Welcome to the new semester. Check your timetable.',
  (SELECT id FROM users WHERE email = 'admin1@campus.com'), NULL, 'Computer Science'),
('Business faculty meeting', 'There will be a meeting for all Business students next week.',
  (SELECT id FROM users WHERE email = 'admin1@campus.com'), NULL, 'Business'),
('CS101 Quiz 1', 'Quiz 1 will be in the next lecture. Review chapters 1 and 2.',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com'), (SELECT id FROM courses WHERE code = 'CS101'), NULL),
('BA101 Assignment', 'Assignment 1 is uploaded. Deadline is in one week.',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com'), (SELECT id FROM courses WHERE code = 'BA101'), NULL);

-- Events (future dates)
INSERT INTO events (title, description, location, event_date, created_by) VALUES
('Career Day', 'Meet companies and learn about internships.', 'Main Hall', '2027-02-10 10:00:00',
  (SELECT id FROM users WHERE email = 'admin1@campus.com')),
('Programming Contest', 'Team contest for all students.', 'Lab 1', '2027-02-20 09:00:00',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
('Marketing Workshop', 'Workshop about social media marketing.', 'Room B201', '2027-03-05 12:00:00',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com'));

-- Materials (2 links per course)
INSERT INTO materials (course_id, title, type, url, uploaded_by) VALUES
((SELECT id FROM courses WHERE code = 'CS101'), 'Java Tutorial', 'link', 'https://www.w3schools.com/java/',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
((SELECT id FROM courses WHERE code = 'CS101'), 'Java Documentation', 'link', 'https://docs.oracle.com/javase/tutorial/',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
((SELECT id FROM courses WHERE code = 'CS201'), 'Data Structures Visualizer', 'link', 'https://visualgo.net/',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
((SELECT id FROM courses WHERE code = 'CS201'), 'GeeksforGeeks DS', 'link', 'https://www.geeksforgeeks.org/data-structures/',
  (SELECT id FROM users WHERE email = 'instructor1@campus.com')),
((SELECT id FROM courses WHERE code = 'BA101'), 'Management Basics', 'link', 'https://www.investopedia.com/terms/m/management.asp',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com')),
((SELECT id FROM courses WHERE code = 'BA101'), 'Harvard Business Review', 'link', 'https://hbr.org/',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com')),
((SELECT id FROM courses WHERE code = 'BA201'), 'Marketing Intro', 'link', 'https://www.investopedia.com/terms/m/marketing.asp',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com')),
((SELECT id FROM courses WHERE code = 'BA201'), 'HubSpot Marketing Blog', 'link', 'https://blog.hubspot.com/marketing',
  (SELECT id FROM users WHERE email = 'instructor2@campus.com'));