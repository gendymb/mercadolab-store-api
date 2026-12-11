-- ======================================
-- Add Stripe payment_intent_id to transactions
-- ======================================

ALTER TABLE transactions
ADD COLUMN payment_intent_id VARCHAR(255);

-- Optional: enforce uniqueness if each PaymentIntent maps to one transaction
CREATE UNIQUE INDEX idx_transactions_payment_intent_id
    ON transactions (payment_intent_id)
    WHERE payment_intent_id IS NOT NULL;
