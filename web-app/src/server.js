require('dotenv').config();
const path = require('path');
const express = require('express');
const { HttpError } = require('./utils/validate');

const app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, '..', 'public')));   // HTML / CSS / JS frontend

app.use('/items', require('./routes/items'));

// Unknown URL
app.use((req, res) => res.status(404).json({ error: `Route not found: ${req.method} ${req.originalUrl}` }));

// Central error handler -> JSON with a proper status code
// eslint-disable-next-line no-unused-vars
app.use((err, req, res, next) => {
  if (err instanceof HttpError) return res.status(err.status).json({ error: err.message });
  if (err.type === 'entity.parse.failed') return res.status(400).json({ error: 'Invalid JSON body' });
  if (err.code === '23514') return res.status(400).json({ error: 'Value rejected by a database constraint' });
  if (err.code === '22P02') return res.status(400).json({ error: 'Invalid value format' });
  console.error(err);
  res.status(500).json({ error: 'Internal server error' });
});

const PORT = process.env.PORT || 3000;
if (require.main === module) {
  app.listen(PORT, () => console.log(`LMS web app running on http://localhost:${PORT}`));
}
module.exports = app;
