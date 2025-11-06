-- Users
INSERT INTO users (id, username, email, active, created_at)
VALUES (1, 'john_doe', 'john@example.com', true, CURRENT_TIMESTAMP),
       (2, 'jane_smith', 'jane@example.com', true, CURRENT_TIMESTAMP),
       (3, 'bob_johnson', 'bob@example.com', true, CURRENT_TIMESTAMP),
       (4, 'alice_williams', 'alice@example.com', false, CURRENT_TIMESTAMP);

-- User Roles
INSERT INTO user_roles (user_id, role)
VALUES (1, 'ADMIN'),
       (1, 'USER'),
       (2, 'USER'),
       (3, 'USER'),
       (3, 'MANAGER'),
       (4, 'USER');

-- Products
INSERT INTO products (id, name, description, price, category, stock_quantity)
VALUES (1, 'Laptop', 'High-performance laptop', 1200.00, 'Electronics', 50),
       (2, 'Mouse', 'Wireless mouse', 25.00, 'Electronics', 200),
       (3, 'Keyboard', 'Mechanical keyboard', 80.00, 'Electronics', 150),
       (4, 'Desk Chair', 'Ergonomic office chair', 350.00, 'Furniture', 30),
       (5, 'Monitor', '27-inch 4K monitor', 450.00, 'Electronics', 40),
       (6, 'Desk Lamp', 'LED desk lamp', 35.00, 'Furniture', 100),
       (7, 'Notebook', 'Spiral notebook pack', 15.00, 'Stationery', 500),
       (8, 'Pen Set', 'Premium pen set', 20.00, 'Stationery', 300);

-- Product Tags
INSERT INTO product_tags (product_id, tag)
VALUES (1, 'technology'),
       (1, 'portable'),
       (1, 'work'),
       (2, 'technology'),
       (2, 'wireless'),
       (3, 'technology'),
       (3, 'gaming'),
       (4, 'office'),
       (4, 'comfort'),
       (5, 'technology'),
       (5, 'display'),
       (6, 'office'),
       (6, 'lighting'),
       (7, 'writing'),
       (7, 'school'),
       (8, 'writing'),
       (8, 'premium');

-- Orders
INSERT INTO orders (id, user_id, total_amount, status, created_at)
VALUES (1, 1, 1305.00, 'DELIVERED', CURRENT_TIMESTAMP),
       (2, 2, 80.00, 'SHIPPED', CURRENT_TIMESTAMP),
       (3, 1, 450.00, 'PENDING', CURRENT_TIMESTAMP),
       (4, 3, 385.00, 'CONFIRMED', CURRENT_TIMESTAMP);

-- Order Items
INSERT INTO order_items (id, order_id, product_id, quantity, price)
VALUES (1, 1, 1, 1, 1200.00),
       (2, 1, 2, 1, 25.00),
       (3, 1, 3, 1, 80.00),
       (4, 2, 3, 1, 80.00),
       (5, 3, 5, 1, 450.00),
       (6, 4, 4, 1, 350.00),
       (7, 4, 6, 1, 35.00);
