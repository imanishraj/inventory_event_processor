CREATE TABLE inventory_items (
    sku             VARCHAR(50)  PRIMARY KEY,
    product_name    VARCHAR(255) NOT NULL,
    stock_level     INTEGER      NOT NULL DEFAULT 0,
    reorder_point   INTEGER      NOT NULL DEFAULT 10
);

-- Seed some products so the dashboard isn't empty
INSERT INTO inventory_items (sku, product_name, stock_level, reorder_point) VALUES
    ('SKU-001', 'Wireless Headphones',  150, 20),
    ('SKU-002', 'USB-C Hub',            43,  15),
    ('SKU-003', 'Mechanical Keyboard',  8,   25),
    ('SKU-004', 'Laptop Stand',         200, 30),
    ('SKU-005', 'Webcam 1080p',         12,  20);