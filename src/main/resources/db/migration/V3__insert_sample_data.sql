
-- ======================================
-- CATEGORIES & SUBCATEGORIES
-- ======================================
INSERT INTO categories (name) VALUES
('Electrónica'),
('Alimentos'),
('Ropa');

INSERT INTO subcategories (name, category_id) VALUES
('Celulares', 1),
('Laptops', 1),
('Snacks', 2),
('Bebidas', 2),
('Camisas', 3),
('Zapatos', 3);

-- ======================================
-- USERS
-- ======================================
INSERT INTO users (first_name, last_name, email, role, credit, ci, phone_number, password, is_enabled, "timestamp")
VALUES
('Juan', 'Pérez', 'admin@example.invalid', 'admin', null, '12345678', '555-1111', '$2a$10$OeGtk0Udxlr0pOjb7AhdzuGV7sx4iNRPRWYGgl.V3sqhR0/hrol7y', true, now()),
('Ana', 'Gómez', 'seller@example.invalid', 'seller', null, '87654321', '555-2222', '$2a$10$OeGtk0Udxlr0pOjb7AhdzuGV7sx4iNRPRWYGgl.V3sqhR0/hrol7y', true, now()),
('Carlos', 'Ramos', 'buyer@example.invalid', 'buyer', 0, null, '555-3333', '$2a$10$OeGtk0Udxlr0pOjb7AhdzuGV7sx4iNRPRWYGgl.V3sqhR0/hrol7y', true, now()),
('Manu', 'Valdez', 'manager@example.invalid', 'manager', null, '11223344', '555-3333', '$2a$10$OeGtk0Udxlr0pOjb7AhdzuGV7sx4iNRPRWYGgl.V3sqhR0/hrol7y', true, now());

-- ======================================
-- BENEFICIARIES
-- ======================================
INSERT INTO beneficiaries (buyer_id, first_name, last_name, ci, is_active)
VALUES
(3, 'Lucía', 'Pérez', '99887766', true),
(3, 'Marco', 'Pérez', '99887767', true);

-- ======================================
-- GENERIC PRODUCTS
-- ======================================
INSERT INTO generic_products (name, min_price, max_price, description, image, is_visible, is_featured, subcategory_id)
VALUES
('iPhone 14', 800, 1200, 'Smartphone Apple', null, true, true, 1),
('Laptop HP', 500, 900, 'Laptop para trabajo', null, true, false, 2),
('Coca-Cola', 1, 2, 'Bebida gaseosa', null, true, false, 4);

-- ======================================
-- PRODUCTS
-- ======================================
INSERT INTO products (name, price, quantity, unit, subtotal, is_enabled, subcategory_id, generic_product_id, "timestamp")
VALUES
('iPhone 14 - 128GB', 900, 5, 'unit', 4500, true, 1, 1, now()),
('HP ProBook 450', 650, 3, 'unit', 1950, true, 2, 2, now()),
('Coca-Cola 1L', 1.5, 100, 'bottle', 150, true, 4, 3, now());

-- ======================================
-- TRANSACTIONS
-- ======================================
INSERT INTO transactions (user_id, amount, transaction_type, "timestamp", description)
VALUES
(1, 50, 'debit', now(), 'Compra de iPhone'),
(2, 200, 'credit', now(), 'Venta de productos'),
(1, 20, 'debit', now(), 'Compra de Coca-Cola');

-- ======================================
-- EXCHANGE RATES
-- ======================================
INSERT INTO exchange_rates (rate, defined_by, "timestamp")
VALUES
(37.5, 1, now());

