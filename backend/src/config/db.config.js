// Database & Firebase Configuration
module.exports = {
  dbHost: process.env.DB_HOST || 'localhost',
  dbPort: process.env.DB_PORT || 5432,
  dbName: process.env.DB_NAME || 'tms_db',
  jwtSecret: process.env.JWT_SECRET || 'tms_secret_key_2026'
};
