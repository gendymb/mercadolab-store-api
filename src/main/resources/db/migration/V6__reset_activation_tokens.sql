-- ======================================
-- Reset all user activation tokens
-- ======================================

UPDATE users
SET activation_token = NULL
WHERE activation_token IS NOT NULL;
