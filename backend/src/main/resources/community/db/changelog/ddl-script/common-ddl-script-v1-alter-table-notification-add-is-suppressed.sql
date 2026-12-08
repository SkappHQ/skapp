-- liquibase formatted sql

-- changeset UmeshaLiyanage:common-ddl-script-v1-alter-table-notification-add-column-is-suppressed
ALTER TABLE `notification`
    ADD COLUMN `is_suppressed` BOOLEAN;

-- rollback ALTER TABLE `notification` DROP COLUMN `is_suppressed`;
