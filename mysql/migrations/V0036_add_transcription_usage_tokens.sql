-- ============================================================================
-- Transcription Usage Token & Metadata Storage
-- Date: 2026-04-02
-- ============================================================================

ALTER TABLE transcription_log
    ADD COLUMN model_name VARCHAR(100) NULL AFTER model_response,
    ADD COLUMN usage_tokens JSON NULL AFTER model_name,
    ADD COLUMN usage_metadata JSON NULL AFTER usage_tokens,
    ADD COLUMN cost_usd DECIMAL(16,8) NULL AFTER usage_metadata;
