INSERT INTO instructors (id, name, email) VALUES
  (1, 'Instructor 1', 'instructor1@example.com')
ON CONFLICT DO NOTHING;

INSERT INTO instructors (id, name, email) VALUES
  (2, 'Instructor 2', 'instructor2@example.com')
ON CONFLICT DO NOTHING;

INSERT INTO courses (id, title, status, instructor_id) VALUES
  (1, 'First Course', 'ACTIVE', 1),
  (2, 'Second Course', 'ACTIVE', 1),
  (3, '3rd Course', 'INACTIVE', 1),
  (4, '4th Course', 'INACTIVE', 2),
  (5, 'Fifth Course', 'COMPLETED', 2)
ON CONFLICT DO NOTHING;
