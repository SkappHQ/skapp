-- liquibase formatted sql

-- changeset SanithuGunasena:people-ddl-script-v1-alter-table-job-title-modify-column-title-name
ALTER TABLE `job_title`
    MODIFY COLUMN `title_name` varchar(100) NOT NULL;

-- rollback ALTER TABLE `job_title` MODIFY COLUMN `title_name` varchar(50) NOT NULL;
