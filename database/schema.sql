CREATE DATABASE IF NOT EXISTS sos_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sos_db;

CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS contacts (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id  INT NOT NULL,
    name     VARCHAR(100) NOT NULL,
    phone    VARCHAR(30)  NOT NULL,
    relation VARCHAR(50)  NOT NULL,
    priority INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS alerts (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    category    VARCHAR(30)  NOT NULL,
    location    VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    message     TEXT NOT NULL,
    created_at  BIGINT NOT NULL,
    resolved    TINYINT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS alert_deliveries (
    alert_id     INT NOT NULL,
    position     INT NOT NULL,
    contact_info VARCHAR(255) NOT NULL,
    status       VARCHAR(50)  NOT NULL,
    PRIMARY KEY (alert_id, position),
    FOREIGN KEY (alert_id) REFERENCES alerts(id) ON DELETE CASCADE
);
