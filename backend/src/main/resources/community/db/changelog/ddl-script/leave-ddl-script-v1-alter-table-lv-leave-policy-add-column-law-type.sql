-- liquibase formatted sql

-- changeset SanithuGunasena:leave-ddl-script-v1-alter-table-lv-leave-policy-add-column-law-type
ALTER TABLE `lv_leave_policy`
    ADD COLUMN `law_type` text;

-- rollback ALTER TABLE `lv_leave_policy` DROP COLUMN `law_type`;
