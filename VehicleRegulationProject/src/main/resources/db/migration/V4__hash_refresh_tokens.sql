-- Lab 6 Advanced: refresh tokens are stored as SHA-256 hashes, never in plain text.
--
-- Existing rows contain plain-text tokens; they cannot be converted (we would need the raw
-- tokens to hash them), so they are removed. Affected users simply log in again.
DELETE FROM refresh_tokens;

ALTER TABLE refresh_tokens RENAME COLUMN token TO token_hash;

-- A SHA-256 hash in hex is always exactly 64 characters
ALTER TABLE refresh_tokens ALTER COLUMN token_hash TYPE VARCHAR(64);
