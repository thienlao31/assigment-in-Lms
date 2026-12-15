// Creates the table and demo data from ../database/postgres_schema.sql:  npm run db:init
const fs = require('fs');
const path = require('path');
const pool = require('./db');

(async () => {
  try {
    const sql = fs.readFileSync(path.join(__dirname, '..', '..', 'database', 'postgres_schema.sql'), 'utf8');
    await pool.query(sql);
    console.log('Table "assignments" created and filled with demo data.');
  } catch (err) {
    console.error('Database initialisation failed:', err.message);
    process.exitCode = 1;
  } finally {
    await pool.end();
  }
})();
