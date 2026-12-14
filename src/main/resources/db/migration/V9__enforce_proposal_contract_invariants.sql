CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
-- Guard business invariants even if another writer bypasses the service.
CREATE UNIQUE INDEX uq_proposals_one_accepted_per_job
    ON proposals(job_id) WHERE status = 'ACCEPTED';
ALTER TABLE proposals ADD CONSTRAINT chk_proposals_cover_letter
    CHECK (length(trim(cover_letter)) > 0);
ALTER TABLE proposals ADD CONSTRAINT chk_proposals_currency
    CHECK (currency_code ~ '^[A-Z]{3}$');
ALTER TABLE contracts ADD CONSTRAINT fk_contract_job_client
    FOREIGN KEY (job_id, client_user_id) REFERENCES jobs(id, client_user_id);
ALTER TABLE contracts ADD CONSTRAINT fk_contract_proposal_parties
    FOREIGN KEY (proposal_id, job_id, freelancer_user_id)
    REFERENCES proposals(id, job_id, freelancer_user_id);
ALTER TABLE contracts ADD CONSTRAINT chk_contract_parties
    CHECK (client_user_id <> freelancer_user_id);
ALTER TABLE contracts ADD CONSTRAINT chk_contract_amount CHECK (amount > 0);
ALTER TABLE contracts ADD CONSTRAINT chk_contract_duration CHECK (duration_days > 0);
CREATE TRIGGER trg_proposals_updated_at BEFORE UPDATE ON proposals
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_contracts_updated_at BEFORE UPDATE ON contracts
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
