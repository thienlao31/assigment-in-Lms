-- PostgreSQL: database "lms", table "assignments"
-- Create the database first:  CREATE DATABASE lms;
DROP TABLE IF EXISTS assignments;

CREATE TABLE assignments (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description TEXT,
    course      VARCHAR(100) NOT NULL,
    due_date    DATE NOT NULL,
    max_points  INTEGER NOT NULL
                CONSTRAINT assignments_points_valid CHECK (max_points BETWEEN 1 AND 100),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO assignments (title, description, course, due_date, max_points) VALUES
  ('Console E-Commerce in Java', 'Classes, inheritance, encapsulation, UML diagram', 'Object-Oriented Programming', '2026-10-20', 100),
  ('REST API with Node.js',      'Express + PostgreSQL, CRUD for e-commerce',          'Web Development',            '2026-11-25', 100),
  ('Repository Pattern',         'PostgreSQL and MongoDB behind one interface',        'Software Design',            '2027-01-15',  50),
  ('Database ER Diagram',        'Design a normalized schema for an LMS',              'Databases',                  '2027-02-01',  30);
