-- Run ONCE as root, before reset.sql: the database and the account the API logs in with.
-- The password is a class-only value; set DB_PASSWORD if you choose another one.
CREATE DATABASE IF NOT EXISTS shelterdb;
CREATE USER IF NOT EXISTS 'shelterapp'@'localhost' IDENTIFIED BY 'shelterapp1234';
GRANT ALL PRIVILEGES ON shelterdb.* TO 'shelterapp'@'localhost';
