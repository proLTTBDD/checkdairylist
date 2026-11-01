-- =======================================================
-- DailyFlow Database Schema
-- Phien ban: 1.0 | Ngay: 2026-10-25
-- LUU Y: Day la schema MAU. Nhom can doi chieu va
--        dieu chinh theo schema da duoc chot chinh thuc.
-- =======================================================

CREATE DATABASE IF NOT EXISTS dailyflow_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dailyflow_db;

-- Bang users: luu tai khoan nguoi dung
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bang categories: danh muc cong viec cua tung nguoi dung
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    color       VARCHAR(7),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bang tasks: cong viec hang ngay
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    category_id BIGINT,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    task_date   DATE         NOT NULL,
    task_time   TIME         NULL,          -- gio thuc hien (co the de trong); app dung de dat bao thuc
    priority    ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'MEDIUM',
    status      ENUM('TODO','IN_PROGRESS','DONE') NOT NULL DEFAULT 'TODO',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    -- Index phuc vu truy van: lay task theo user + ngay, user + trang thai
    -- (MySQL khong ho tro CREATE INDEX IF NOT EXISTS nen khai bao ngay trong bang)
    INDEX idx_tasks_user_date (user_id, task_date),
    INDEX idx_tasks_user_status (user_id, status),
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_tasks_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
