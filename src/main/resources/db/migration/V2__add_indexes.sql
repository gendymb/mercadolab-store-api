
-- ============================
-- USERS
-- ============================

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_role ON users (role);

-- ============================
-- BENEFICIARIES
-- ============================

CREATE INDEX idx_beneficiaries_buyer_id ON beneficiaries (buyer_id);
CREATE INDEX idx_beneficiaries_ci ON beneficiaries (ci);

-- ============================
-- PRODUCTS
-- ============================

CREATE INDEX idx_products_subcategory_id ON products (subcategory_id);

-- ============================
-- GENERIC PRODUCTS
-- ============================

CREATE INDEX idx_generic_products_subcategory_id ON generic_products (subcategory_id);
CREATE INDEX idx_generic_products_is_visible ON generic_products (is_visible);
CREATE INDEX idx_generic_products_is_featured ON generic_products (is_featured);

-- ============================
-- SUBCATEGORIES / CATEGORIES
-- ============================

CREATE INDEX idx_subcategories_category_id ON subcategories (category_id);

-- ============================
-- TRANSACTIONS
-- ============================

CREATE INDEX idx_transactions_user_id ON transactions (user_id);
CREATE INDEX idx_transactions_seller_id ON transactions (seller_id);
CREATE INDEX idx_transactions_transaction_type ON transactions (transaction_type);
CREATE INDEX idx_transactions_timestamp ON transactions ("timestamp");

