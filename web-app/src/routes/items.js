const express = require('express');
const pool = require('../db');
const { HttpError, parseId, FIELDS } = require('../utils/validate');

const router = express.Router();
const wrap = fn => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

/** Validates ALL fields (used by POST and PUT). Optional description may be missing. */
function readFull(body) {
  return {
    title: FIELDS.title(body.title),
    description: FIELDS.description(body.description),
    course: FIELDS.course(body.course),
    due_date: FIELDS.due_date(body.due_date),
    max_points: FIELDS.max_points(body.max_points)
  };
}

// GET /items - list all
router.get('/', wrap(async (req, res) => {
  const { rows } = await pool.query('SELECT * FROM assignments ORDER BY id');
  res.json(rows);
}));

// GET /items/:id - one item
router.get('/:id', wrap(async (req, res) => {
  const { rows } = await pool.query('SELECT * FROM assignments WHERE id = $1', [parseId(req.params.id)]);
  if (rows.length === 0) throw new HttpError(404, 'Item not found');
  res.json(rows[0]);
}));

// POST /items - create
router.post('/', wrap(async (req, res) => {
  const d = readFull(req.body);
  const { rows } = await pool.query(
    `INSERT INTO assignments (title, description, course, due_date, max_points)
     VALUES ($1, $2, $3, $4, $5) RETURNING *`,
    [d.title, d.description, d.course, d.due_date, d.max_points]
  );
  res.status(201).location(`/items/${rows[0].id}`).json(rows[0]);
}));

// PUT /items/:id - replace all fields
router.put('/:id', wrap(async (req, res) => {
  const id = parseId(req.params.id);
  const d = readFull(req.body);
  const { rows } = await pool.query(
    `UPDATE assignments SET title = $1, description = $2, course = $3, due_date = $4, max_points = $5
     WHERE id = $6 RETURNING *`,
    [d.title, d.description, d.course, d.due_date, d.max_points, id]
  );
  if (rows.length === 0) throw new HttpError(404, 'Item not found');
  res.json(rows[0]);
}));

// PATCH /items/:id - change only the fields that are sent
router.patch('/:id', wrap(async (req, res) => {
  const id = parseId(req.params.id);
  const sets = [];
  const values = [];
  for (const [field, validator] of Object.entries(FIELDS)) {
    if (req.body[field] !== undefined) {
      values.push(validator(req.body[field]));
      sets.push(`${field} = $${values.length}`);       // field names come from the whitelist FIELDS
    }
  }
  if (sets.length === 0) throw new HttpError(400, 'No valid fields to update');
  values.push(id);
  const { rows } = await pool.query(
    `UPDATE assignments SET ${sets.join(', ')} WHERE id = $${values.length} RETURNING *`, values);
  if (rows.length === 0) throw new HttpError(404, 'Item not found');
  res.json(rows[0]);
}));

// DELETE /items/:id
router.delete('/:id', wrap(async (req, res) => {
  const { rowCount } = await pool.query('DELETE FROM assignments WHERE id = $1', [parseId(req.params.id)]);
  if (rowCount === 0) throw new HttpError(404, 'Item not found');
  res.status(204).end();
}));

module.exports = router;
