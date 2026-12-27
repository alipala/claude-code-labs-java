-- Made-up orders, so that the API has something to show.
INSERT INTO orders (id, customer_id, placed_on, status) VALUES
    (1, 501, DATE '2026-12-01', 'SHIPPED'),
    (2, 502, DATE '2026-12-01', 'NEW'),
    (3, 503, DATE '2026-12-01', 'CANCELLED'),
    (4, 501, DATE '2026-12-02', 'NEW'),
    (5, 504, DATE '2026-12-02', 'SHIPPED'),
    (6, 505, DATE '2026-12-03', 'NEW');

INSERT INTO order_lines (order_id, sku, product, category, quantity, unit_price) VALUES
    (1, 'HOM-101', 'Desk lamp',      'home',  1, 34.95),
    (1, 'BOK-201', 'Notebook',       'books', 3,  4.50),
    (2, 'TOY-301', 'Building set',   'toys',  1, 59.99),
    (3, 'HOM-102', 'Coffee grinder', 'home',  1, 89.00),
    (4, 'BOK-202', 'Novel',          'books', 2, 12.75),
    (4, 'TOY-302', 'Puzzle',         'toys',  1, 18.40),
    (5, 'HOM-101', 'Desk lamp',      'home',  2, 34.95),
    (6, 'BOK-203', 'Cookbook',       'books', 1, 27.50);

ALTER TABLE orders ALTER COLUMN id RESTART WITH 1001;
