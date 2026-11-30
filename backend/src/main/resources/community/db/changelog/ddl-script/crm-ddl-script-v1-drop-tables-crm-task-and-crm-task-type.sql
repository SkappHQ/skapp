-- liquibase formatted sql

-- changeset UmeshaLiyanage:crm-ddl-script-v1-drop-tables-crm-task-and-crm-task-type
DROP TABLE IF EXISTS `crm_task`;
DROP TABLE IF EXISTS `crm_task_type`;

-- rollback CREATE TABLE IF NOT EXISTS `crm_task_type`(`id` bigint NOT NULL AUTO_INCREMENT,`name` text NOT NULL,`order_index` int DEFAULT NULL,PRIMARY KEY (`id`)) ENGINE = InnoDB;
-- rollback CREATE TABLE IF NOT EXISTS `crm_task`(`id` bigint NOT NULL AUTO_INCREMENT,`created_by` text DEFAULT NULL,`created_date` datetime(6) DEFAULT NULL,`last_modified_by` text DEFAULT NULL,`last_modified_date` datetime(6) DEFAULT NULL,`name` text NOT NULL,`type_id` bigint NOT NULL,`priority` text NOT NULL,`is_completed` boolean NOT NULL DEFAULT FALSE,`due_at` datetime(6) DEFAULT NULL,`notes` text DEFAULT NULL,`owner_id` bigint NOT NULL,`contact_id` bigint DEFAULT NULL,`company_id` bigint DEFAULT NULL,`deal_id` bigint DEFAULT NULL,`is_deleted` boolean NOT NULL DEFAULT FALSE,PRIMARY KEY (`id`),CONSTRAINT `FK_crm_task_crm_task_type_type_id` FOREIGN KEY (`type_id`) REFERENCES `crm_task_type` (`id`),CONSTRAINT `FK_crm_task_employee_owner_id` FOREIGN KEY (`owner_id`) REFERENCES `employee` (`employee_id`),CONSTRAINT `FK_crm_task_crm_contact_contact_id` FOREIGN KEY (`contact_id`) REFERENCES `crm_contact` (`id`),CONSTRAINT `FK_crm_task_crm_company_company_id` FOREIGN KEY (`company_id`) REFERENCES `crm_company` (`id`),CONSTRAINT `FK_crm_task_crm_deal_deal_id` FOREIGN KEY (`deal_id`) REFERENCES `crm_deal` (`id`)) ENGINE = InnoDB;
