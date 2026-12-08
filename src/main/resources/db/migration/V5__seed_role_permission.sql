
INSERT INTO roles (name, description) VALUES
('USER',       'Default role for every registered user'),
('CLIENT',     'Can post jobs and hire freelancers'),
('FREELANCER', 'Can apply to jobs and deliver work'),
('ADMIN',      'Platform administrator')
ON CONFLICT (name) DO NOTHING;


INSERT INTO permissions (name, description) VALUES
-- USER
('USER_VIEW_ACCOUNT',        'View own account'),
('USER_UPDATE_ACCOUNT',      'Update own account'),
('USER_CHANGE_PASSWORD',     'Change own password'),
('USER_DELETE_ACCOUNT',      'Delete own account'),

-- PROFILE
('PROFILE_VIEW',             'View profile'),
('PROFILE_CREATE',           'Create profile'),
('PROFILE_UPDATE',           'Update profile'),
('PROFILE_DELETE',           'Delete profile'),

-- SKILL
('SKILL_VIEW',               'View skills'),
('SKILL_ADD',                'Add skill to profile'),
('SKILL_UPDATE',             'Update skill proficiency'),
('SKILL_REMOVE',             'Remove skill from profile'),

-- JOB
('JOB_VIEW',                 'View jobs'),
('JOB_CREATE',               'Create job'),
('JOB_UPDATE',               'Update job'),
('JOB_DELETE',               'Delete job'),
('JOB_PUBLISH',              'Publish job'),
('JOB_CLOSE',                'Close job'),
('JOB_REOPEN',               'Reopen job'),

-- PROPOSAL
('PROPOSAL_VIEW',            'View proposals'),
('PROPOSAL_CREATE',          'Submit proposal'),
('PROPOSAL_UPDATE',          'Update proposal'),
('PROPOSAL_WITHDRAW',        'Withdraw proposal'),
('PROPOSAL_ACCEPT',          'Accept proposal'),
('PROPOSAL_REJECT',          'Reject proposal'),

-- CONTRACT
('CONTRACT_VIEW',            'View contracts'),
('CONTRACT_CREATE',          'Create contract'),
('CONTRACT_UPDATE',          'Update contract'),
('CONTRACT_ACCEPT',          'Accept contract'),
('CONTRACT_REJECT',          'Reject contract'),
('CONTRACT_TERMINATE',       'Terminate contract'),

-- MILESTONE
('MILESTONE_VIEW',           'View milestones'),
('MILESTONE_CREATE',         'Create milestone'),
('MILESTONE_UPDATE',         'Update milestone'),
('MILESTONE_DELETE',         'Delete milestone'),
('MILESTONE_COMPLETE',       'Mark milestone complete'),

-- SUBMISSION
('SUBMISSION_VIEW',          'View submissions'),
('SUBMISSION_CREATE',        'Submit work'),
('SUBMISSION_UPDATE',        'Update submission'),
('SUBMISSION_REVIEW',        'Review submission'),
('SUBMISSION_APPROVE',       'Approve submission'),
('SUBMISSION_REQUEST_REVISION','Request revision'),

-- PAYMENT
('PAYMENT_VIEW',             'View payments'),
('PAYMENT_CREATE',           'Create payment'),
('PAYMENT_PROCESS',          'Process payment'),
('PAYMENT_RELEASE',          'Release payment'),
('PAYMENT_REFUND',           'Refund payment'),
('PAYMENT_VIEW_HISTORY',     'View payment history'),

-- REVIEW
('REVIEW_VIEW',              'View reviews'),
('REVIEW_CREATE',            'Create review'),
('REVIEW_UPDATE',            'Update review'),
('REVIEW_DELETE',            'Delete review')
ON CONFLICT (name) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'USER'
  AND p.name IN (
    'USER_VIEW_ACCOUNT','USER_UPDATE_ACCOUNT','USER_CHANGE_PASSWORD','USER_DELETE_ACCOUNT',
    'PROFILE_VIEW','PROFILE_CREATE','PROFILE_UPDATE','PROFILE_DELETE',
    'SKILL_VIEW','SKILL_ADD','SKILL_UPDATE','SKILL_REMOVE',
    'JOB_VIEW',
    'PROPOSAL_VIEW',
    'CONTRACT_VIEW',
    'MILESTONE_VIEW',
    'SUBMISSION_VIEW',
    'PAYMENT_VIEW','PAYMENT_VIEW_HISTORY',
    'REVIEW_VIEW','REVIEW_CREATE','REVIEW_UPDATE'
  )
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'CLIENT'
  AND p.name IN (
    -- Job management
    'JOB_CREATE','JOB_UPDATE','JOB_DELETE','JOB_PUBLISH','JOB_CLOSE','JOB_REOPEN',
    -- Proposal (xem, accept/reject)
    'PROPOSAL_ACCEPT','PROPOSAL_REJECT',
    -- Contract
    'CONTRACT_CREATE','CONTRACT_UPDATE','CONTRACT_ACCEPT','CONTRACT_REJECT','CONTRACT_TERMINATE',
    -- Milestone
    'MILESTONE_CREATE','MILESTONE_UPDATE','MILESTONE_DELETE','MILESTONE_COMPLETE',
    -- Submission (review, approve, request revision)
    'SUBMISSION_REVIEW','SUBMISSION_APPROVE','SUBMISSION_REQUEST_REVISION',
    -- Payment
    'PAYMENT_CREATE','PAYMENT_PROCESS','PAYMENT_RELEASE','PAYMENT_REFUND',
    -- Review
    'REVIEW_DELETE'
  )
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'FREELANCER'
  AND p.name IN (
    -- Proposal
    'PROPOSAL_CREATE','PROPOSAL_UPDATE','PROPOSAL_WITHDRAW',
    -- Contract
    'CONTRACT_ACCEPT','CONTRACT_REJECT',
    -- Submission
    'SUBMISSION_CREATE','SUBMISSION_UPDATE',
    -- Payment (rút tiền — có thể cần thêm permission WITHDRAW sau này)
    'PAYMENT_VIEW_HISTORY',
    -- Review
    'REVIEW_DELETE'
  )
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
