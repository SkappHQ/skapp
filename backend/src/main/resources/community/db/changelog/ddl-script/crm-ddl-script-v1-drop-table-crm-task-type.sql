-- liquibase formatted sql

-- changeset UmeshaLiyanage:crm-ddl-script-v1-drop-table-crm-task-type
DROP TABLE IF EXISTS `crm_task_type`;

-- rollback CREATE TABLE IF NOT EXISTS `crm_task_type`(`id` bigint NOT NULL AUTO_INCREMENT,`name` text NOT NULL,`order_index` int DEFAULT NULL,PRIMARY KEY (`id`)) ENGINE = InnoDB;
