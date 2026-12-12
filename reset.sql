-- Back to the starting state: 3 accounts, 4 dogs, 6 adoption requests.
-- Run inside shelterdb (USE shelterdb;) before starting the server, the tests or api.http.
-- Children first when dropping, parents first when creating (the foreign keys need that order).
DROP TABLE IF EXISTS adoption_request;
DROP TABLE IF EXISTS dog;
DROP TABLE IF EXISTS app_user;

-- Accounts. password_hash holds a BCrypt hash (60 characters), never the password.
CREATE TABLE app_user (
    id             BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(20)  NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    CONSTRAINT uq_app_user_username UNIQUE (username)
);

-- Parent: the dogs the admin manages.
CREATE TABLE dog (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    breed       VARCHAR(50)  NOT NULL,
    age_years   INT          NOT NULL,
    arrived_on  DATE         NOT NULL,
    CONSTRAINT chk_dog_age CHECK (age_years >= 0)
);

-- Child: a user's request to meet a dog. The owner is an account, set from the login.
-- The UNIQUE key is the last guard for rule A (one request per user per dog).
CREATE TABLE adoption_request (
    id          BIGINT        AUTO_INCREMENT PRIMARY KEY,
    dog_id      BIGINT        NOT NULL,
    owner_id    BIGINT        NOT NULL,
    created_at  DATETIME      NOT NULL,
    visit_date  DATE          NOT NULL,
    message     VARCHAR(500)  NOT NULL,
    CONSTRAINT fk_request_dog   FOREIGN KEY (dog_id)   REFERENCES dog (id),
    CONSTRAINT fk_request_owner FOREIGN KEY (owner_id) REFERENCES app_user (id),
    CONSTRAINT uq_request_dog_owner UNIQUE (dog_id, owner_id)
);

-- Three accounts (ids 1, 2, 3). Passwords (for class only): admin1234, anna1234, ben1234
INSERT INTO app_user (username, password_hash, role) VALUES ('admin', '$2a$10$/ueRDxeXviSMRb6ROWkpJOBw15xZUboNuNLZNjZQRw8AzZdueHMR6', 'ADMIN');
INSERT INTO app_user (username, password_hash, role) VALUES ('anna',  '$2a$10$4BT2HPeHb1SPRdJRH./dK.WVZdWycX7DJuFeQ10A4R3IZKDtjbP6G', 'USER');
INSERT INTO app_user (username, password_hash, role) VALUES ('ben',   '$2a$10$zu4EoIfU750Wyu1qcwWC5Oe.mHGk1uCkc8udEfCXvNEnSN/7jMGLm', 'USER');

-- Four dogs (ids 1 to 4). Luna (4) has no requests, so P5 can delete her; Max (1) gives 409.
INSERT INTO dog (name, breed, age_years, arrived_on) VALUES ('Max',   'Beagle',          3, '2026-09-14');
INSERT INTO dog (name, breed, age_years, arrived_on) VALUES ('Bella', 'Labrador',        5, '2026-10-02');
INSERT INTO dog (name, breed, age_years, arrived_on) VALUES ('Rocky', 'German Shepherd', 8, '2026-10-21');
INSERT INTO dog (name, breed, age_years, arrived_on) VALUES ('Luna',  'Husky',           1, '2026-11-18');

-- Six requests: anna (2) has 1, 2, 3; ben (3) has 4, 5, 6. Anna already has one for Max (rule A).
-- Visit dates are counted from the day of the reset, so they are always 1 to 14 days ahead (rule B).
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (1, 2, NOW(), CURDATE() + INTERVAL 3 DAY,  'I have a garden and walk every morning.');
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (2, 2, NOW(), CURDATE() + INTERVAL 5 DAY,  'Bella looks calm, a good fit for my flat.');
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (3, 2, NOW(), CURDATE() + INTERVAL 10 DAY, 'I grew up with a German Shepherd.');
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (1, 3, NOW(), CURDATE() + INTERVAL 2 DAY,  'My kids would love a beagle like Max.');
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (2, 3, NOW(), CURDATE() + INTERVAL 7 DAY,  'I work from home and can be with her all day.');
INSERT INTO adoption_request (dog_id, owner_id, created_at, visit_date, message) VALUES (3, 3, NOW(), CURDATE() + INTERVAL 14 DAY, 'I am looking for a calm older dog.');
