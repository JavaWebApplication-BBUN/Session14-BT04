-- Tạo database
CREATE DATABASE IF NOT EXISTS rikkei_mall;
USE rikkei_mall;

-- Dữ liệu mẫu cho sản phẩm
INSERT INTO products (name, price, stock_quantity, is_active, version) VALUES
('iPhone 15 Pro Max', 34990000, 50, true, 0),
('Samsung Galaxy S24 Ultra', 31990000, 30, true, 0),
('MacBook Air M3', 27990000, 20, true, 0),
('iPad Pro 13 inch', 32990000, 15, true, 0),
('AirPods Pro 2', 6790000, 100, true, 0);
