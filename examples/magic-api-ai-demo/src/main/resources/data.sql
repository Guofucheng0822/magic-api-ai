DELETE FROM demo_order;
DELETE FROM demo_user;

INSERT INTO demo_user (id, username, display_name, email, create_time) VALUES
    (1, 'alice', 'Alice', 'alice@example.com', TIMESTAMP '2026-01-10 09:00:00'),
    (2, 'bob', 'Bob', 'bob@example.com', TIMESTAMP '2026-02-15 11:30:00'),
    (3, 'carol', 'Carol', 'carol@example.com', TIMESTAMP '2026-03-20 16:45:00');

INSERT INTO demo_order (id, user_id, order_no, amount, status, create_time) VALUES
    (101, 1, 'ORD-1001', 99.50, 'PAID', TIMESTAMP '2026-03-01 10:00:00'),
    (102, 1, 'ORD-1002', 12.00, 'PENDING', TIMESTAMP '2026-03-18 14:20:00'),
    (103, 2, 'ORD-2001', 250.00, 'PAID', TIMESTAMP '2026-03-22 08:15:00'),
    (104, 3, 'ORD-3001', 45.80, 'CANCELLED', TIMESTAMP '2026-03-25 19:00:00');
