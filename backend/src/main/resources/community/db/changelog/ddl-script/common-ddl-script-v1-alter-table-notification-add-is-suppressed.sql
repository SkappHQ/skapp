-- liquibase formatted sql

-- changeset umesha:common-ddl-script-v1-alter-table-notification-add-column-is-suppressed
ALTER TABLE `notification`
    ADD COLUMN `is_suppressed` BOOLEAN NOT NULL DEFAULT 0;

-- rollback ALTER TABLE `notification` DROP COLUMN `is_suppressed`;
