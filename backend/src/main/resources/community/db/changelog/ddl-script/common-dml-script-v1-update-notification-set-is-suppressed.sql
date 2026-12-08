-- liquibase formatted sql

-- changeset UmeshaLiyanage:common-dml-script-v1-update-notification-set-is-suppressed
UPDATE `notification` SET `is_suppressed` = false;

-- rollback SELECT 1;
