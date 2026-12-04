-- Sample business tables for AI schema / query demos (MySQL)
CREATE TABLE IF NOT EXISTS demo_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(64) NOT NULL,
    display_name VARCHAR(128),
    email VARCHAR(128),
    create_time TIMESTAMP NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS demo_order (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_no VARCHAR(64) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    create_time TIMESTAMP NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
