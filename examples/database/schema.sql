-- Users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);

SELECT name, COUNT(*) AS total FROM users WHERE active = TRUE GROUP BY name HAVING COUNT(*) > 1;
