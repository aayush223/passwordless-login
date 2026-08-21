DELETE FROM otp_verifications
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (PARTITION BY email ORDER BY created_at DESC, id DESC) AS row_number
        FROM otp_verifications
    ) duplicates
    WHERE row_number > 1
);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_otp_verifications_email'
    ) THEN
        ALTER TABLE otp_verifications
            ADD CONSTRAINT uk_otp_verifications_email UNIQUE (email);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_otp_verifications_expires_at
    ON otp_verifications (expires_at);
