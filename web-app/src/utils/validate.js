class HttpError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

const bad = message => new HttpError(400, message);

function parseId(value) {
  const n = Number(value);
  if (!Number.isInteger(n) || n <= 0) throw bad('id must be a positive integer');
  return n;
}

function text(value, field, { required = true, max = 255 } = {}) {
  if (value === undefined || value === null || value === '') {
    if (required) throw bad(`${field} is required`);
    return null;
  }
  if (typeof value !== 'string') throw bad(`${field} must be a string`);
  if (value.trim() === '' && required) throw bad(`${field} is required`);
  if (value.length > max) throw bad(`${field} must be at most ${max} characters`);
  return value.trim();
}

function date(value, field) {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) throw bad(`${field} must be a date in YYYY-MM-DD format`);
  const d = new Date(value + 'T00:00:00Z');
  if (Number.isNaN(d.getTime()) || d.toISOString().slice(0, 10) !== value) throw bad(`${field} is not a valid date`);
  return value;
}

function points(value, field) {
  const n = typeof value === 'string' && value.trim() !== '' ? Number(value) : value;
  if (!Number.isInteger(n) || n < 1 || n > 100) throw bad(`${field} must be a whole number between 1 and 100`);
  return n;
}

/** Validators for each editable field of an assignment (API names are snake_case). */
const FIELDS = {
  title: v => text(v, 'title', { max: 150 }),
  description: v => text(v, 'description', { required: false, max: 2000 }),
  course: v => text(v, 'course', { max: 100 }),
  due_date: v => date(v, 'due_date'),
  max_points: v => points(v, 'max_points')
};

module.exports = { HttpError, parseId, FIELDS };
