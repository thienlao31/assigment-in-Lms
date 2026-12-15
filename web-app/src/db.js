require('dotenv').config();
const { Pool, types } = require('pg');

// DATE (OID 1082) is returned as a plain 'YYYY-MM-DD' string, without time-zone conversion
types.setTypeParser(1082, value => value);

const pool = new Pool({
  connectionString: process.env.DATABASE_URL || 'postgresql://postgres:postgres@localhost:5432/lms'
});

module.exports = pool;
