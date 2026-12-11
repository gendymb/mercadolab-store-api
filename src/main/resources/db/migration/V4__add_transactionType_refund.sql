ALTER TABLE transactions
DROP CONSTRAINT IF EXISTS transactions_check;

ALTER TABLE transactions
ADD CONSTRAINT transactions_check CHECK (((amount > (0)::numeric)
AND ((transaction_type)::text = ANY ((ARRAY[
'debit'::character varying,
'credit'::character varying,
'refund'::character varying])::text[]))));