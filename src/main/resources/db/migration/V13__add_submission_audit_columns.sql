-- Audit columns inherited from Auditable by the Module 06 entities.
ALTER TABLE submissions ADD COLUMN deleted_at TIMESTAMP;
ALTER TABLE submission_files ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE submission_files ADD COLUMN deleted_at TIMESTAMP;
CREATE TRIGGER trg_submission_files_updated_at
    BEFORE UPDATE ON submission_files
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
