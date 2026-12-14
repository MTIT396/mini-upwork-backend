-- Preserve existing contracts while aligning with the agreed draft.
ALTER TABLE contracts RENAME COLUMN amount TO total_amount;
ALTER TABLE contracts DROP CONSTRAINT chk_contract_duration;
ALTER TABLE contracts DROP CONSTRAINT chk_contract_amount;
ALTER TABLE contracts DROP COLUMN duration_days;
ALTER TABLE contracts DROP CONSTRAINT contracts_job_id_key;
ALTER TABLE contracts ADD COLUMN title VARCHAR(200);
ALTER TABLE contracts ADD COLUMN terms TEXT;
ALTER TABLE contracts ADD COLUMN start_at TIMESTAMP;
ALTER TABLE contracts ADD COLUMN end_at TIMESTAMP;
UPDATE contracts c SET title = j.title FROM jobs j WHERE j.id = c.job_id;
ALTER TABLE contracts ALTER COLUMN title SET NOT NULL;
ALTER TABLE contracts ALTER COLUMN status SET DEFAULT 'PENDING';
-- Status lifecycle will be defined by the Contract module.
ALTER TABLE contracts DROP CONSTRAINT chk_contract_status;
ALTER TABLE contracts ADD CONSTRAINT uq_contracts_id_parties UNIQUE (id, client_user_id, freelancer_user_id);
ALTER TABLE contracts ADD CONSTRAINT uq_contracts_id_client UNIQUE (id, client_user_id);
ALTER TABLE contracts ADD CONSTRAINT uq_contracts_id_freelancer UNIQUE (id, freelancer_user_id);
