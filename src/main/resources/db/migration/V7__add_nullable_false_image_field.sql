UPDATE generic_products
SET image = ''
WHERE image IS NULL;

ALTER TABLE generic_products
ALTER COLUMN image SET NOT NULL;
