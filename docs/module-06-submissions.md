# Module 06 - Work Delivery & Submission

All routes use /api/v1 and the existing bearer authentication and ResponseAPI envelope.

## Submission routes

- POST /milestones/{milestoneId}/submissions: JSON {"note":"Delivery notes"}, returns 201.
- GET /milestones/{milestoneId}/submissions?page=0&size=20: paginated history, newest version first (maximum 100 items/page).
- GET /submissions/{id}: submission details.
- PATCH /submissions/{id}/approve: no body.
- PATCH /submissions/{id}/request-revision: JSON {"reviewFeedback":"Please fix the failing tests"}.

The contract must be ACTIVE. Only its freelancer may submit against a PENDING or IN_PROGRESS milestone. A new version is allowed only after the previous version is REVISION_REQUESTED; one PENDING version at a time. Only the contract client can review the latest PENDING version. Approve completes the milestone and records completedAt; request revision keeps it IN_PROGRESS. No payment is created by this module.

## Attachment routes

- POST /submissions/{id}/files: multipart/form-data with part named file, returns 201.
- GET /submissions/{id}/files: attachment metadata.
- DELETE /submissions/{id}/files/{fileId}: remove an attachment from the latest PENDING submission only.
- GET /submissions/{id}/files/{fileId}/download: authenticated binary download, usable through the returned fileUrl.

Attachments can only be added/deleted by the contract freelancer while the contract is ACTIVE and submission is the latest PENDING version. Once reviewed, old versions and their files are frozen. Both contract parties can list/download the files, including reviewed versions. No public static file directory is exposed.

Default storage is ./var/submission-files, configurable through app.submission-files.directory. File size defaults to 10 MiB (app.submission-files.max-bytes and spring.servlet.multipart.max-file-size). Local storage is for a single application instance; use a shared/object storage provider before running multiple replicas. File bytes are cleaned up on transaction rollback; deletes remove bytes after database commit. Failed post-commit cleanup is logged for operational retry. A process crash can leave orphaned local bytes; object storage lifecycle/reconciliation is the upgrade path.

## Architecture and checks

Controller -> controller mapper -> service DTO -> transactional service -> processor -> provider -> JPA repository; service mapper maps entities to DTOs. Submission content is immutable at both JPA and SQL trigger levels; only its first review can update review fields. Contract locks serialize submit/review/file changes with milestone mutations.

Migration: V12__create_submissions_and_submission_files.sql. Earlier migrations are unchanged.

Run focused tests:

    mvn -o test "-Dtest=ProposalServiceTest,Submission*Test"

The PostgreSQL migration test is opt-in. It reads existing datasource settings, applies migrations only to a randomly named schema in a transaction, checks constraints, then rolls back. In PowerShell:

    $env:RUN_SUBMISSION_DB_TEST='true'
    mvn -o test -Dtest=SubmissionMigrationTest

Do not use an application context test to validate migrations against a shared database: the existing default profile uses Hibernate ddl-auto=update.
