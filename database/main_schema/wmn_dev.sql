-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: wmn_dev
-- ------------------------------------------------------
-- Server version	8.4.5

CREATE DATABASE `wmn_dev`;
USE `wmn_dev`;

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `appointment`
--

DROP TABLE IF EXISTS `appointment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment` (
  `appointment_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `doctor_timeslots_id` bigint DEFAULT NULL,
  `apts_code` varchar(20) DEFAULT NULL,
  `apts_date` date DEFAULT NULL,
  `apts_starts_at` datetime DEFAULT NULL,
  `apts_ends_at` datetime DEFAULT NULL,
  `apts_status` enum('TENTATIVE','CONFIRMED','COMPLETED','CANCELLED') DEFAULT NULL,
  `apts_meeting_id` bigint DEFAULT NULL,
  `apts_total_amount` decimal(10,2) DEFAULT NULL,
  `is_free_appointment` tinyint(1) DEFAULT NULL,
  `apts_payment_id` bigint DEFAULT NULL,
  `apts_consultation_mode` enum('ONLINE','OFFLINE') DEFAULT NULL,
  `apts_clinical_category_id` bigint DEFAULT NULL,
  `apts_appt_type_id` bigint DEFAULT NULL,
  `apts_reason` text,
  `apts_symptoms` text,
  `apts_notes` text,
  `hold_expires_at` datetime DEFAULT NULL,
  `apts_cancelled_at` datetime DEFAULT NULL,
  `apts_cancellation_reason` text,
  `apts_cancelled_by_patient_id` bigint DEFAULT NULL,
  `apts_cancelled_by_staff_id` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `version` bigint DEFAULT NULL,
  PRIMARY KEY (`appointment_id`),
  KEY `idx_appointment_branch` (`branch_id`),
  KEY `idx_appointment_patient` (`patient_id`),
  KEY `idx_appointment_doctor` (`doctor_id`),
  KEY `idx_appointment_timeslots` (`doctor_timeslots_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment`
--

LOCK TABLES `appointment` WRITE;
/*!40000 ALTER TABLE `appointment` DISABLE KEYS */;
INSERT INTO `appointment` VALUES (1,1,NULL,1202512161,2,1,'APPT-20251216192805','2025-12-16','2025-12-16 20:00:00','2025-12-16 20:30:00','CANCELLED',NULL,500.00,0,1,'ONLINE',1,1,'Some reason',NULL,NULL,NULL,'2025-12-16 19:38:59','testing reason',NULL,1,'2025-12-16 19:28:06',1,'2025-12-16 19:38:59',1,3);
/*!40000 ALTER TABLE `appointment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_meeting`
--

DROP TABLE IF EXISTS `appointment_meeting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_meeting` (
  `appointment_meeting_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint DEFAULT NULL,
  `doctor_link` varchar(255) DEFAULT NULL,
  `co_host_link` varchar(255) DEFAULT NULL,
  `patient_link` varchar(255) DEFAULT NULL,
  `co_participant_link` varchar(255) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_meeting_id`),
  KEY `idx_appointment_meeting_appt` (`appointment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_meeting`
--

LOCK TABLES `appointment_meeting` WRITE;
/*!40000 ALTER TABLE `appointment_meeting` DISABLE KEYS */;
INSERT INTO `appointment_meeting` VALUES (1,1,'a56ed43154e44ba5b671a1823edfa17e','89d006d434b44b79bb282237428ad5ef','1e426211e26d411682c1789e5e4e6ff4','7070e95581f74848b15f397f43d8a236','2025-12-16 19:34:44','2025-12-16 19:34:44');
/*!40000 ALTER TABLE `appointment_meeting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_notifications`
--

DROP TABLE IF EXISTS `appointment_notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_notifications` (
  `appointment_notification_id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `aptn_recipient_type` text,
  `aptn_recipient_id` text,
  `aptn_channel_type` text,
  `aptn_notification_type` text,
  `aptn_message_content` text,
  `aptn_reminder_flag` tinyint DEFAULT NULL,
  `aptn_reminder_type` text,
  `aptn_reminder_datetime` datetime DEFAULT NULL,
  `aptn_sent_status` text,
  `aptn_sent_datetime` datetime DEFAULT NULL,
  `aptn_error_message` text,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_notification_id`),
  KEY `idx_appt_notif_branch` (`branch_id`),
  KEY `idx_appt_notif_appt` (`appointment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_notifications`
--

LOCK TABLES `appointment_notifications` WRITE;
/*!40000 ALTER TABLE `appointment_notifications` DISABLE KEYS */;
/*!40000 ALTER TABLE `appointment_notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_payment`
--

DROP TABLE IF EXISTS `appointment_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_payment` (
  `appointment_payments_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint DEFAULT NULL,
  `appt_payment_uid` varchar(32) DEFAULT NULL,
  `appy_payment_status` varchar(50) DEFAULT NULL,
  `appy_payment_amount` decimal(10,2) DEFAULT NULL,
  `appy_payment_reference` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`appointment_payments_id`),
  KEY `idx_appointment_payment_appt` (`appointment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_payment`
--

LOCK TABLES `appointment_payment` WRITE;
/*!40000 ALTER TABLE `appointment_payment` DISABLE KEYS */;
INSERT INTO `appointment_payment` VALUES (1,1,'6f990197fa7c4acbb4085ae575c007b9','SUCCESS',500.00,'order_RsJ8MhzwnxLvXL','2025-12-16 19:28:06',1,'2025-12-16 19:34:45',2);
/*!40000 ALTER TABLE `appointment_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_refund`
--

DROP TABLE IF EXISTS `appointment_refund`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_refund` (
  `appointment_refund_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `appointment_payment_id` bigint DEFAULT NULL,
  `refund_uid` varchar(32) DEFAULT NULL,
  `refund_amount` decimal(10,2) NOT NULL,
  `refund_reason` varchar(500) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `initiated_by_staff_id` bigint DEFAULT NULL,
  `initiated_by_patient_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`appointment_refund_id`),
  KEY `idx_appointment_refund_facility` (`facility_id`),
  KEY `idx_appointment_refund_appt` (`appointment_id`),
  KEY `idx_appointment_refund_payment` (`appointment_payment_id`),
  KEY `idx_appointment_refund_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_refund`
--

LOCK TABLES `appointment_refund` WRITE;
/*!40000 ALTER TABLE `appointment_refund` DISABLE KEYS */;
INSERT INTO `appointment_refund` VALUES (1,1,1,1,'bb21ec9cc885460f9355ef0f99623b0a',250.00,'Appointment cancelled','PENDING',1,NULL,'2025-12-16 19:38:59','2025-12-16 19:38:59',0);
/*!40000 ALTER TABLE `appointment_refund` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_reschedule`
--

DROP TABLE IF EXISTS `appointment_reschedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_reschedule` (
  `appointment_reschedule_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint NOT NULL,
  `prev_slot_id` bigint DEFAULT NULL,
  `prev_starts_at` datetime DEFAULT NULL,
  `prev_ends_at` datetime DEFAULT NULL,
  `prev_doctor_id` bigint DEFAULT NULL,
  `new_slot_id` bigint DEFAULT NULL,
  `new_starts_at` datetime DEFAULT NULL,
  `new_ends_at` datetime DEFAULT NULL,
  `new_doctor_id` bigint DEFAULT NULL,
  `reschedule_reason` text,
  `rescheduled_by` bigint DEFAULT NULL,
  `rescheduled_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_reschedule_id`),
  KEY `idx_appointment_reschedule_appt` (`appointment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_reschedule`
--

LOCK TABLES `appointment_reschedule` WRITE;
/*!40000 ALTER TABLE `appointment_reschedule` DISABLE KEYS */;
/*!40000 ALTER TABLE `appointment_reschedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_type_master`
--

DROP TABLE IF EXISTS `appointment_type_master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_type_master` (
  `appointment_type_master_id` int NOT NULL,
  `aptm_apt_type_name` varchar(50) DEFAULT NULL,
  `aptm_description` varchar(200) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_type_master_id`),
  KEY `appointment_type_master_facility_staff_createdby` (`created_by`),
  KEY `appointment_type_master_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `appointment_type_master_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `appointment_type_master_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_type_master`
--

LOCK TABLES `appointment_type_master` WRITE;
/*!40000 ALTER TABLE `appointment_type_master` DISABLE KEYS */;
INSERT INTO `appointment_type_master` VALUES (1,'First-time','First-time consultation',1,'2025-12-16 13:57:26',NULL,NULL,1,'2025-12-16 19:27:26',NULL,NULL),(2,'Follow-up','Follow-up consultation',1,'2025-12-16 13:57:26',NULL,NULL,1,'2025-12-16 19:27:26',NULL,NULL),(3,'Reports review','Reports review consultation',1,'2025-12-16 13:57:26',NULL,NULL,1,'2025-12-16 19:27:26',NULL,NULL);
/*!40000 ALTER TABLE `appointment_type_master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `audit_log__id` int NOT NULL AUTO_INCREMENT,
  `audt_tbl_name` text,
  `audt_action` varchar(5) DEFAULT NULL,
  `audt_column_name` text,
  `audt_record_id` text,
  `audt_old_value` text,
  `audt_new_value` text,
  `audt_user_name` varchar(100) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`audit_log__id`),
  KEY `audit_log_facility_staff_createdby` (`created_by`),
  KEY `audit_log_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `audit_log_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `audit_log_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (1,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(2,'facility',NULL,'fcty_address_line1','1','ADDRESS LINE 1','XYZ Place','1',NULL,NULL,NULL,NULL),(3,'facility',NULL,'fcty_address_landmark','1','LANDMARK','XYZ Landmark','1',NULL,NULL,NULL,NULL),(4,'facility',NULL,'fcty_city','1','CITY NAME','Banglore','1',NULL,NULL,NULL,NULL),(5,'facility',NULL,'fcty_state','1','STATE NAME','Karnata','1',NULL,NULL,NULL,NULL),(6,'facility',NULL,'fcty_pincode','1','000000','571101','1',NULL,NULL,NULL,NULL),(7,'facility',NULL,'fcty_country','1','COUNTRY NAME','India','1',NULL,NULL,NULL,NULL),(8,'facility',NULL,'fcty_contact_number','1','PHONE NUMBER','9876543210','1',NULL,NULL,NULL,NULL),(9,'facility',NULL,'fcty_email','1','EMAIL ADDRESS','16102000.raghu@gmail.com','1',NULL,NULL,NULL,NULL),(10,'facility',NULL,'fcty_website','1','WEBSITE URL',NULL,'1',NULL,NULL,NULL,NULL),(11,'facility',NULL,'fcty_teleconsultation_phone','1','PHONE NUMBER','6363703772','1',NULL,NULL,NULL,NULL),(12,'facility',NULL,'updated_by','1',NULL,'1','1',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clinical_category_master`
--

DROP TABLE IF EXISTS `clinical_category_master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clinical_category_master` (
  `clinical_category_id` bigint NOT NULL AUTO_INCREMENT,
  `cctm_name` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`clinical_category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clinical_category_master`
--

LOCK TABLES `clinical_category_master` WRITE;
/*!40000 ALTER TABLE `clinical_category_master` DISABLE KEYS */;
INSERT INTO `clinical_category_master` VALUES (1,'Gynae'),(2,'Antenatal'),(3,'Post-natal'),(4,'General');
/*!40000 ALTER TABLE `clinical_category_master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `config`
--

DROP TABLE IF EXISTS `config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint NOT NULL,
  `config_key` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `config_value` longtext COLLATE utf8mb4_unicode_ci,
  `data_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `config_group` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_facility_key` (`facility_id`,`config_key`),
  KEY `idx_facility_id` (`facility_id`),
  KEY `idx_config_key` (`config_key`),
  KEY `idx_config_group` (`config_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `config`
--

LOCK TABLES `config` WRITE;
/*!40000 ALTER TABLE `config` DISABLE KEYS */;
/*!40000 ALTER TABLE `config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `current_pregnancy`
--

DROP TABLE IF EXISTS `current_pregnancy`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `current_pregnancy` (
  `current_pregnancy_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `cprg_patient_preg_id` int DEFAULT NULL,
  `cprg_lmp_date` date DEFAULT NULL,
  `cprg_edd_date` date DEFAULT NULL,
  `cprg_scan_edd_date` date DEFAULT NULL,
  `cprg_pregnancy_end_date` date DEFAULT NULL,
  `cprg_pregnancy_outcome` text,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`current_pregnancy_id`),
  KEY `current_pregnancy_facility_staff_createdby` (`created_by`),
  KEY `current_pregnancy_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `current_pregnancy_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `current_pregnancy_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `current_pregnancy`
--

LOCK TABLES `current_pregnancy` WRITE;
/*!40000 ALTER TABLE `current_pregnancy` DISABLE KEYS */;
/*!40000 ALTER TABLE `current_pregnancy` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_availability`
--

DROP TABLE IF EXISTS `doctor_availability`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_availability` (
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `doctor_availability_id` int NOT NULL AUTO_INCREMENT,
  `doctor_id` int DEFAULT NULL,
  `davl_consultation_type` text,
  `davl_day_of_week` text,
  `davl_start_time` time DEFAULT NULL,
  `davl_end_time` time DEFAULT NULL,
  `davl_slot_duration` int DEFAULT NULL,
  `davl_buffer_time` int DEFAULT NULL,
  `davl_break_slots` json DEFAULT NULL,
  `davl_effective_from` date DEFAULT NULL,
  `davl_effective_to` date DEFAULT NULL,
  `davl_is_recurring` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_availability_id`),
  KEY `fk_doctor_availability_facility` (`facility_id`),
  KEY `fk_doctor_availability_facility_branch` (`branch_id`),
  KEY `fk_doctor_availability_facility_staff` (`doctor_id`),
  KEY `doctor_availability_facility_staff_createdby` (`created_by`),
  KEY `doctor_availability_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `doctor_availability_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_availability_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_doctor_availability_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `fk_doctor_availability_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_doctor_availability_facility_staff` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_availability`
--

LOCK TABLES `doctor_availability` WRITE;
/*!40000 ALTER TABLE `doctor_availability` DISABLE KEYS */;
/*!40000 ALTER TABLE `doctor_availability` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_consultation_fee`
--

DROP TABLE IF EXISTS `doctor_consultation_fee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_consultation_fee` (
  `doctor_consultation_fee_id` bigint NOT NULL AUTO_INCREMENT,
  `doctor_id` bigint DEFAULT NULL,
  `appointment_type_master_id` bigint DEFAULT NULL,
  `dcnf_fee_amount` decimal(10,2) DEFAULT NULL,
  `dcdf_min_amount` decimal(10,2) NOT NULL,
  `dcdf_max_amount` decimal(10,2) NOT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_consultation_fee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_consultation_fee`
--

LOCK TABLES `doctor_consultation_fee` WRITE;
/*!40000 ALTER TABLE `doctor_consultation_fee` DISABLE KEYS */;
/*!40000 ALTER TABLE `doctor_consultation_fee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_details`
--

DROP TABLE IF EXISTS `doctor_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_details` (
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `ddet_speciality` varchar(255) DEFAULT NULL,
  `ddet_qualification` varchar(100) DEFAULT NULL,
  `ddet_medical_registration_no` varchar(255) DEFAULT NULL,
  `ddet_medical_certificate_url` varchar(100) DEFAULT NULL,
  `ddet_career_start_date` date DEFAULT NULL,
  `ddet_facility_join_date` date DEFAULT NULL,
  `ddet_overall_years_of_experience` int DEFAULT NULL,
  `ddet_digital_signature_url` varchar(100) DEFAULT NULL,
  `online_consultation_fee` varchar(100) DEFAULT NULL,
  `offline_consultation_fee` varchar(100) DEFAULT NULL,
  `ddet_facebook_link` varchar(100) DEFAULT NULL,
  `ddet_linkedin_link` varchar(100) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  KEY `doctor_details_facility` (`facility_id`),
  KEY `doctor_details_facility_branch` (`branch_id`),
  KEY `doctor_details_facility_staff` (`doctor_id`),
  KEY `doctor_details_facility_staff_createdby` (`created_by`),
  KEY `doctor_details_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `doctor_details_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `doctor_details_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `doctor_details_facility_staff` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_details_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_details_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_details`
--

LOCK TABLES `doctor_details` WRITE;
/*!40000 ALTER TABLE `doctor_details` DISABLE KEYS */;
INSERT INTO `doctor_details` VALUES (NULL,NULL,2,'General Physician','MBBS','9876543210',NULL,'2025-12-15','2025-12-16',0,NULL,NULL,NULL,NULL,NULL,1,'2025-12-16 19:24:19',1,'2025-12-16 19:24:19');
/*!40000 ALTER TABLE `doctor_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_nonworking_days`
--

DROP TABLE IF EXISTS `doctor_nonworking_days`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_nonworking_days` (
  `doctor_nonworking_days_id` int NOT NULL AUTO_INCREMENT,
  `doctor_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `dnwd_trans_id` int DEFAULT NULL,
  `dnwd_leave_date` text,
  `dnwd_from_datetime` time DEFAULT NULL,
  `dnwd_to_datetime` time DEFAULT NULL,
  `dnwd_reason` text,
  `dnwd_description` text,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_nonworking_days_id`),
  KEY `doctor_nonworking_days_facility_branch` (`branch_id`),
  KEY `doctor_nonworking_days_facility_staff` (`doctor_id`),
  KEY `doctor_nonworking_days_facility_staff_createdby` (`created_by`),
  KEY `doctor_nonworking_days_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `doctor_nonworking_days_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `doctor_nonworking_days_facility_staff` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_nonworking_days_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_nonworking_days_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_nonworking_days`
--

LOCK TABLES `doctor_nonworking_days` WRITE;
/*!40000 ALTER TABLE `doctor_nonworking_days` DISABLE KEYS */;
/*!40000 ALTER TABLE `doctor_nonworking_days` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor_timeslots`
--

DROP TABLE IF EXISTS `doctor_timeslots`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor_timeslots` (
  `doctor_timeslots_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` bigint DEFAULT NULL,
  `doctor_availability_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `dtsl_slot_date` date DEFAULT NULL,
  `dtsl_slot_starts_at` datetime DEFAULT NULL,
  `dtsl_slot_ends_at` datetime DEFAULT NULL,
  `dtsl_is_booked` tinyint DEFAULT NULL,
  `dtsl_booked_by` text,
  `dtsl_booking_date` date DEFAULT NULL,
  `dtsl_status` enum('Booked','Available','On Hold','Unavailable','Cancelled') DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `hold_expires_at` datetime DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `version` bigint DEFAULT '0',
  PRIMARY KEY (`doctor_timeslots_id`),
  KEY `idx_dtsl_branch` (`branch_id`),
  KEY `idx_dtsl_doctor` (`doctor_id`),
  KEY `idx_dtsl_date` (`dtsl_slot_date`),
  KEY `idx_dtsl_appt` (`appointment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_timeslots`
--

LOCK TABLES `doctor_timeslots` WRITE;
/*!40000 ALTER TABLE `doctor_timeslots` DISABLE KEYS */;
INSERT INTO `doctor_timeslots` VALUES (1,1,1,NULL,2,'2025-12-16','2025-12-16 20:00:00','2025-12-16 20:30:00',0,NULL,NULL,'Available',NULL,NULL,NULL,NULL,NULL,1,'2025-12-16 19:24:33',1,'2025-12-16 19:38:59',3);
/*!40000 ALTER TABLE `doctor_timeslots` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `email_configuration`
--

DROP TABLE IF EXISTS `email_configuration`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `email_configuration` (
  `email_configuration_id` int NOT NULL,
  `facility_id` int DEFAULT NULL,
  `emcn_host` varchar(100) DEFAULT NULL,
  `emcn_port` int DEFAULT NULL,
  `emcn_username` varchar(100) DEFAULT NULL,
  `emcn_password` varchar(255) DEFAULT NULL,
  `emcn_from_email` varchar(100) DEFAULT NULL,
  `emcn_display_name` varchar(100) DEFAULT NULL,
  `emcn_encryption_type` enum('SSL','TLS','NONE') DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`email_configuration_id`),
  KEY `email_configuration_facility` (`facility_id`),
  KEY `email_configuration_fee_facility_staff_createdby` (`created_by`),
  KEY `email_configuration_fee_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `email_configuration_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `email_configuration_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `email_configuration_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `email_configuration`
--

LOCK TABLES `email_configuration` WRITE;
/*!40000 ALTER TABLE `email_configuration` DISABLE KEYS */;
/*!40000 ALTER TABLE `email_configuration` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `email_templates`
--

DROP TABLE IF EXISTS `email_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `email_templates` (
  `email_template_id` int NOT NULL,
  `facility_id` int DEFAULT NULL,
  `notification_channel_master_id` int DEFAULT NULL,
  `emtp_subject` varchar(255) DEFAULT NULL,
  `emtp_body_html` text,
  `emtp__placeholders` json DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`email_template_id`),
  KEY `email_template_facility` (`facility_id`),
  KEY `email_templates_fee_facility_staff_createdby` (`created_by`),
  KEY `email_templates_fee_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `email_template_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `email_templates_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `email_templates_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `email_templates`
--

LOCK TABLES `email_templates` WRITE;
/*!40000 ALTER TABLE `email_templates` DISABLE KEYS */;
/*!40000 ALTER TABLE `email_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facility`
--

DROP TABLE IF EXISTS `facility`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facility` (
  `facility_id` int NOT NULL AUTO_INCREMENT,
  `fcty_name` varchar(150) DEFAULT NULL,
  `fcty_type` enum('Clinic','Hospital') DEFAULT NULL,
  `fcty_logo` varchar(200) DEFAULT NULL,
  `fcty_address_line1` varchar(200) DEFAULT NULL,
  `fcty_address_landmark` varchar(200) DEFAULT NULL,
  `fcty_city` varchar(100) DEFAULT NULL,
  `fcty_state` varchar(100) DEFAULT NULL,
  `fcty_pincode` varchar(6) DEFAULT NULL,
  `fcty_country` varchar(50) DEFAULT NULL,
  `fcty_contact_number` varchar(15) DEFAULT NULL,
  `fcty_website` varchar(50) DEFAULT NULL,
  `fcty_email` varchar(150) DEFAULT NULL,
  `fcty_code` varchar(20) DEFAULT NULL,
  `fcty_abbrevation` varchar(20) DEFAULT NULL,
  `fcty_printablename` varchar(20) DEFAULT NULL,
  `fcty_latitude` varchar(20) DEFAULT NULL,
  `fcty_longitude` varchar(20) DEFAULT NULL,
  `fcty_teleconsultation_phone` varchar(20) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`facility_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility`
--

LOCK TABLES `facility` WRITE;
/*!40000 ALTER TABLE `facility` DISABLE KEYS */;
INSERT INTO `facility` VALUES (1,'WMN Healthcare','Hospital',NULL,'XYZ Place','XYZ Landmark','Banglore','Karnata','571101','India','9876543210',NULL,'16102000.raghu@gmail.com','FAC-000001',NULL,NULL,NULL,NULL,'6363703772',1,'2025-12-16 13:53:05',NULL,NULL,NULL,'2025-12-16 19:23:05',1,'2025-12-16 19:36:33');
/*!40000 ALTER TABLE `facility` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facility_branch`
--

DROP TABLE IF EXISTS `facility_branch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facility_branch` (
  `facility_id` int DEFAULT NULL,
  `branch_id` int NOT NULL AUTO_INCREMENT,
  `fbrn_type` enum('Clinic','Hospital') DEFAULT NULL,
  `fbrn_name` varchar(200) DEFAULT NULL,
  `fbrn_logo` varchar(200) DEFAULT NULL,
  `fbrn_address_line1` varchar(200) DEFAULT NULL,
  `fbrn_address_landmark` varchar(200) DEFAULT NULL,
  `fbrn_city` varchar(100) DEFAULT NULL,
  `fbrn_state` varchar(100) DEFAULT NULL,
  `fbrn_pincode` varchar(6) DEFAULT NULL,
  `fbrn_country` varchar(50) DEFAULT NULL,
  `fbrn_contact_number` varchar(15) DEFAULT NULL,
  `fbrn_website` varchar(50) DEFAULT NULL,
  `fbrn_email` varchar(150) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`branch_id`),
  KEY `fk_facility_branch_facility` (`facility_id`),
  CONSTRAINT `fk_facility_branch_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_branch`
--

LOCK TABLES `facility_branch` WRITE;
/*!40000 ALTER TABLE `facility_branch` DISABLE KEYS */;
INSERT INTO `facility_branch` VALUES (1,1,'Clinic','Main Branch',NULL,'ADDRESS LINE 1','LANDMARK','CITY NAME','STATE NAME','000000','COUNTRY NAME','PHONE NUMBER','WEBSITE URL','EMAIL ADDRESS',1,'2025-12-16 13:53:05',NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05');
/*!40000 ALTER TABLE `facility_branch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facility_holiday`
--

DROP TABLE IF EXISTS `facility_holiday`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facility_holiday` (
  `facility_holiday_id` int NOT NULL AUTO_INCREMENT,
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `fhol_trans_id` int DEFAULT NULL,
  `fhol_holiday_date` date DEFAULT NULL,
  `fhol_description` text,
  `fhol_recurrence_type` tinytext,
  `fhol_from_time` time DEFAULT NULL,
  `fhol_to_time` time DEFAULT NULL,
  `fhol_reason` text,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`facility_holiday_id`),
  KEY `fk_facility_holiday_facility` (`facility_id`),
  KEY `fk_facility_holiday_facility_branch` (`branch_id`),
  KEY `facility_holiday_fee_facility_staff_createdby` (`created_by`),
  KEY `facility_holiday_fee_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `facility_holiday_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `facility_holiday_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_facility_holiday_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `fk_facility_holiday_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_holiday`
--

LOCK TABLES `facility_holiday` WRITE;
/*!40000 ALTER TABLE `facility_holiday` DISABLE KEYS */;
/*!40000 ALTER TABLE `facility_holiday` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facility_staff`
--

DROP TABLE IF EXISTS `facility_staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facility_staff` (
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `facility_staff_id` int NOT NULL AUTO_INCREMENT,
  `fstf_first_name` varchar(100) DEFAULT NULL,
  `fstf_last_name` varchar(100) DEFAULT NULL,
  `fstf_user_name` varchar(150) DEFAULT NULL,
  `fstf_email` varchar(60) DEFAULT NULL,
  `fstf_mobile_no` varchar(15) DEFAULT NULL,
  `fstf_gender` enum('MALE','FEMALE') DEFAULT NULL,
  `fstf_password` varchar(255) DEFAULT NULL,
  `fstf_profile_photo` varchar(500) DEFAULT NULL,
  `fstf_display_profilepic` tinyint(1) DEFAULT NULL,
  `staff_role_id` int DEFAULT NULL,
  `fstf_is_email_verified` tinyint(1) DEFAULT NULL,
  `fstf_email_verified_at` datetime DEFAULT NULL,
  `fstf_is_mob_verified` tinyint(1) DEFAULT NULL,
  `fstf_mob_verified_at` datetime DEFAULT NULL,
  `TAC_accepted` tinyint(1) DEFAULT NULL,
  `tac_accepted_at` varchar(200) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`facility_staff_id`),
  KEY `facility_staff_id` (`facility_id`),
  KEY `facility_staff_facility_branch` (`branch_id`),
  KEY `fk_facility_staff_staff_role` (`staff_role_id`),
  CONSTRAINT `facility_staff_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `facility_staff_id` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `fk_facility_staff_staff_role` FOREIGN KEY (`staff_role_id`) REFERENCES `staff_role` (`staff_role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_staff`
--

LOCK TABLES `facility_staff` WRITE;
/*!40000 ALTER TABLE `facility_staff` DISABLE KEYS */;
INSERT INTO `facility_staff` VALUES (1,1,1,'System','Administrator','admin','admin@gmail.com','PHONE NUMBER','MALE','$2a$10$hMIIpfI6jojZdEqGpJXNT.gHwniV4jVafYqmuO4xJm7U.onywMIEG',NULL,0,1,NULL,NULL,NULL,NULL,0,NULL,1,NULL,NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05'),(1,1,2,'Dr Raghavendra','K J','dr_raghavendra_kj','16102000.raghu@gmail.com','9876543210','MALE','$2a$10$bA1cQiVa818yXelkptcOW.hBtMVTLk3KwFIfIBMDJw1o7NkuOSR6a',NULL,1,2,NULL,NULL,NULL,NULL,0,NULL,1,NULL,NULL,NULL,1,'2025-12-16 19:24:19',1,'2025-12-16 19:24:19');
/*!40000 ALTER TABLE `facility_staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `investigation_history`
--

DROP TABLE IF EXISTS `investigation_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `investigation_history` (
  `investigation_history_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `visit_id` int DEFAULT NULL,
  `visit_type` varchar(100) DEFAULT NULL,
  `note_id` int DEFAULT NULL,
  `invh_prescribed_at` datetime DEFAULT NULL,
  `invh_test` text,
  `invh_scans` text,
  `invh_doctor_pres_url` text,
  `invh_test_updated_status` varchar(100) DEFAULT NULL,
  `invh_scan_updated_status` varchar(100) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`investigation_history_id`),
  KEY `investigation_history_facility_staff_facility_staff_id` (`doctor_id`),
  KEY `investigation_history_facility_staff_createdby` (`created_by`),
  KEY `investigation_history_facility_staff_updatedby` (`updated_by`),
  KEY `fk_investigation_history_patient` (`patient_id`),
  KEY `fk_investigation_history_facility_branch` (`branch_id`),
  CONSTRAINT `fk_investigation_history_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_investigation_history_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`),
  CONSTRAINT `investigation_history_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `investigation_history_facility_staff_facility_staff_id` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `investigation_history_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `investigation_history`
--

LOCK TABLES `investigation_history` WRITE;
/*!40000 ALTER TABLE `investigation_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `investigation_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_session`
--

DROP TABLE IF EXISTS `login_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_session` (
  `session_id` bigint NOT NULL AUTO_INCREMENT,
  `user_type` varchar(20) NOT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `identifier` varchar(60) DEFAULT NULL,
  `secret_key` varchar(32) NOT NULL,
  `login_at` datetime NOT NULL,
  `expires_at` datetime NOT NULL,
  `logout_at` datetime DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `logout_reason` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  KEY `idx_staff_id` (`staff_id`),
  KEY `idx_patient_id` (`patient_id`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_is_active` (`is_active`),
  KEY `idx_expires_at` (`expires_at`),
  CONSTRAINT `chk_user_reference` CHECK ((((`user_type` = _utf8mb4'STAFF') and (`staff_id` is not null) and (`patient_id` is null)) or ((`user_type` = _utf8mb4'PATIENT') and (`patient_id` is not null) and (`staff_id` is null))))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_session`
--

LOCK TABLES `login_session` WRITE;
/*!40000 ALTER TABLE `login_session` DISABLE KEYS */;
INSERT INTO `login_session` VALUES (1,'STAFF',1,NULL,'admin@gmail.com','6acbb6c87bf443169b4d96c17a87f37c','2025-12-16 19:23:26','2025-12-17 07:23:26',NULL,'10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL);
/*!40000 ALTER TABLE `login_session` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medical_history`
--

DROP TABLE IF EXISTS `medical_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medical_history` (
  `medical_history_id` int NOT NULL AUTO_INCREMENT,
  `branch_Id` int DEFAULT NULL,
  `patient_id` bigint NOT NULL,
  `mhis_past_history` text,
  `mhis_past_history_has_risk` tinyint(1) DEFAULT NULL,
  `mhis_personal_history` text,
  `mhis_personal_history_has_risk` tinyint(1) DEFAULT NULL,
  `mhis_family_history` text,
  `mhis_family_history_has_risk` tinyint(1) DEFAULT NULL,
  `mhis_present_medication` text,
  `mhis_allergies` text,
  `mhis_surgical_history` text,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`medical_history_id`),
  KEY `notification_channel_master_facility_staff_createdby` (`created_by`),
  KEY `notification_channel_master_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `medical_history_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `medical_history_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `notification_channel_master_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `notification_channel_master_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medical_history`
--

LOCK TABLES `medical_history` WRITE;
/*!40000 ALTER TABLE `medical_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `medical_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification_channel_master`
--

DROP TABLE IF EXISTS `notification_channel_master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_channel_master` (
  `notifications_channels_master_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `ntcm_code` varchar(50) DEFAULT NULL,
  `ntcm_name` varchar(100) DEFAULT NULL,
  `ntcm_description` text,
  `ntcm_sms_enabled` tinyint(1) DEFAULT NULL,
  `ntcm_whatsapp_enabled` tinyint(1) DEFAULT NULL,
  `ntcm_email_enabled` tinyint(1) DEFAULT NULL,
  `ntcm_inapp_enabled` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`notifications_channels_master_id`),
  KEY `fk_notification_channel_master_facility_branch` (`branch_id`),
  CONSTRAINT `fk_notification_channel_master_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification_channel_master`
--

LOCK TABLES `notification_channel_master` WRITE;
/*!40000 ALTER TABLE `notification_channel_master` DISABLE KEYS */;
/*!40000 ALTER TABLE `notification_channel_master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `obstetric_history`
--

DROP TABLE IF EXISTS `obstetric_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `obstetric_history` (
  `obstetric_history_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `patient_id` varchar(20) DEFAULT NULL,
  `ohis_pregnancy_no` int DEFAULT NULL,
  `ohis_pregnancy_year` year DEFAULT NULL,
  `ohis_pregnancy_outcome` varchar(20) DEFAULT NULL,
  `ohis_gestational_age` varchar(20) DEFAULT NULL,
  `ohis_mode_of_delivery` varchar(100) DEFAULT NULL,
  `ohis_baby_gender` enum('Male','Female','Other') DEFAULT NULL,
  `ohis_baby_weight` varchar(7) DEFAULT NULL,
  `ohis_risks` text,
  `ohis_remarks` text,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`obstetric_history_id`),
  KEY `obstetric_history_facility_staff_createdby` (`created_by`),
  KEY `obstetric_history_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `obstetric_history_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `obstetric_history_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `obstetric_history`
--

LOCK TABLES `obstetric_history` WRITE;
/*!40000 ALTER TABLE `obstetric_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `obstetric_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `obstetric_summary`
--

DROP TABLE IF EXISTS `obstetric_summary`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `obstetric_summary` (
  `obstetric_summary_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` smallint DEFAULT NULL,
  `patient_id` bigint NOT NULL,
  `osum_gravida` int DEFAULT NULL,
  `osum_para` int DEFAULT NULL,
  `osum_total_term_births` int DEFAULT NULL,
  `osum_total_preterm_births` int DEFAULT NULL,
  `osum_total_abortions` int DEFAULT NULL,
  `osum_total_living_children` int DEFAULT NULL,
  `osum_total_miscarriages` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`obstetric_summary_id`),
  KEY `obstetric_summary_facility_staff_createdby` (`created_by`),
  KEY `obstetric_summary_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `obstetric_summary_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `obstetric_summary_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `obstetric_summary`
--

LOCK TABLES `obstetric_summary` WRITE;
/*!40000 ALTER TABLE `obstetric_summary` DISABLE KEYS */;
/*!40000 ALTER TABLE `obstetric_summary` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient`
--

DROP TABLE IF EXISTS `patient`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient` (
  `patient_id` bigint NOT NULL,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `pati_name` varchar(50) DEFAULT NULL,
  `pati_profile_picture_url` varchar(255) DEFAULT NULL,
  `pati_hospital_no` varchar(20) DEFAULT NULL,
  `pati_dob` date DEFAULT NULL,
  `pati_age` smallint DEFAULT NULL,
  `pati_occupation` varchar(40) DEFAULT NULL,
  `pati_address_line_1` varchar(80) DEFAULT NULL,
  `pati_address_line_2` varchar(80) DEFAULT NULL,
  `pati_pincode` int DEFAULT NULL,
  `pati_city` varchar(50) DEFAULT NULL,
  `pati_state` varchar(50) DEFAULT NULL,
  `pati_country` varchar(50) DEFAULT NULL,
  `pati_phone_primary` varchar(15) DEFAULT NULL,
  `pati_phone_secondary` varchar(15) DEFAULT NULL,
  `pati_whatsapp_no` varchar(15) DEFAULT NULL,
  `pati_email` varchar(40) DEFAULT NULL,
  `pati_blood_group` varchar(5) DEFAULT NULL,
  `pati_blood_rh_factor` varchar(5) DEFAULT NULL,
  `pati_husband_name` varchar(40) DEFAULT NULL,
  `pati_husband_occupation` varchar(40) DEFAULT NULL,
  `pati_husband_blood_group` varchar(5) DEFAULT NULL,
  `pati_husband_blood_rh_factor` varchar(5) DEFAULT NULL,
  `pati_emergency_contact_name` varchar(50) DEFAULT NULL,
  `pati_emergency_contact_phone` varchar(15) DEFAULT NULL,
  `pati_emergency_contact_relationship` varchar(30) DEFAULT NULL,
  `pati_has_risks` tinyint DEFAULT NULL,
  `pati_risk_factors` varchar(500) DEFAULT NULL,
  `pati_plan_of_management` text,
  `pati_pregnancy_status` tinyint DEFAULT NULL,
  `pati_menstrual_cycle` varchar(15) DEFAULT NULL,
  `pati_basic_comments` varchar(500) DEFAULT NULL,
  `pati_consultant_incharge` varchar(40) DEFAULT NULL,
  `pati_password_hash` varchar(20) DEFAULT NULL,
  `pati_is_init_password_changed` varchar(20) DEFAULT NULL,
  `TAC_accepted` tinyint(1) DEFAULT NULL,
  `TAC_accepted_at` timestamp NULL DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`patient_id`),
  KEY `fk_patient_facility_branch` (`branch_id`),
  KEY `permission_group_facility_staff_createdby` (`created_by`),
  KEY `permission_group_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `fk_patient_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `patient_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `patient_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `permission_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `permission_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `permission_group_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `permission_group_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient`
--

LOCK TABLES `patient` WRITE;
/*!40000 ALTER TABLE `patient` DISABLE KEYS */;
INSERT INTO `patient` VALUES (1202512161,1,1,'Sahana',NULL,'123456789','1999-12-31',25,NULL,'#123 Vijayanagar',NULL,571101,'Banglore','Karnataka','India','9876543210',NULL,'9876543210','16102000.raghu@gmail.com',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'0',0,NULL,1,NULL,NULL,NULL,1,'2025-12-16 19:25:43',1,'2025-12-16 19:25:43');
/*!40000 ALTER TABLE `patient` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient_uploaded_report`
--

DROP TABLE IF EXISTS `patient_uploaded_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient_uploaded_report` (
  `patient_uploaded_report_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` int DEFAULT NULL,
  `branch_id` int NOT NULL,
  `patient_id` bigint DEFAULT NULL,
  `visit_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `visit_type` varchar(50) DEFAULT NULL,
  `purp_report_type` varchar(100) DEFAULT NULL,
  `purp_report_name` varchar(100) DEFAULT NULL,
  `purp_report_url` text,
  `purp_report_done_at` datetime DEFAULT NULL,
  `purp_report_done_location` varchar(45) DEFAULT NULL,
  `purp_report_done_facilityname` varchar(255) DEFAULT NULL,
  `purp_reviewed_at` datetime DEFAULT NULL,
  `purp_description` text,
  `purp_doctor_comments` text,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `updated_by` bigint DEFAULT NULL,
  PRIMARY KEY (`patient_uploaded_report_id`),
  KEY `fk_patient_uploaded_report_facility_branch` (`branch_id`),
  KEY `fk_patient_uploaded_report_patient` (`patient_id`),
  KEY `patient_uploaded_report_facility_staff_createdby` (`created_by`),
  KEY `patient_uploaded_report_facility_staff_facility_staff_id` (`doctor_id`),
  KEY `patient_uploaded_report_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `fk_patient_uploaded_report_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_patient_uploaded_report_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`),
  CONSTRAINT `patient_uploaded_report_facility_staff_facility_staff_id` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient_uploaded_report`
--

LOCK TABLES `patient_uploaded_report` WRITE;
/*!40000 ALTER TABLE `patient_uploaded_report` DISABLE KEYS */;
/*!40000 ALTER TABLE `patient_uploaded_report` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permission`
--

DROP TABLE IF EXISTS `permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission` (
  `permission_id` varchar(100) NOT NULL,
  `perm_name` varchar(100) DEFAULT NULL,
  `perm_description` text,
  `perm_display_order` int DEFAULT NULL,
  `perm_group_id` varchar(100) DEFAULT NULL,
  `perm_implicit_ids` json DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permission`
--

LOCK TABLES `permission` WRITE;
/*!40000 ALTER TABLE `permission` DISABLE KEYS */;
INSERT INTO `permission` VALUES ('email_config_edit','Edit email configuration','Edit email configuration settings.',2,'email_settings','[\"email_config_view\"]',NULL,NULL,NULL,NULL),('email_config_view','View email configuration','View email configuration settings.',1,'email_settings',NULL,NULL,NULL,NULL,NULL),('email_template_create','Create email templates','Create new email templates.',4,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_edit','Edit email templates','Edit existing email templates.',5,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_view','View email templates','View email templates.',3,'email_settings',NULL,NULL,NULL,NULL,NULL),('facility_settings_edit','Edit facility settings','Edit facility profile and settings.',2,'facility_settings','[\"facility_settings_view\"]',NULL,NULL,NULL,NULL),('facility_settings_view','View facility details','View facility profile and core details.',1,'facility_settings',NULL,NULL,NULL,NULL,NULL),('online_appointments_cancel','Cancel appointments','Cancel online appointments.',5,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_create','Create appointments','Create online appointments.',2,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_edit','Edit appointments','Edit online appointments.',3,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_reschedule','Reschedule appointments','Reschedule online appointments.',4,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_view','View appointments','View online appointments.',1,'online_appointments',NULL,NULL,NULL,NULL,NULL),('patient_create','Create patients','Register new patients.',2,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_deactivate','Deactivate patients','Deactivate patient records when required.',4,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_edit','Edit patients','Edit patient information.',3,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_view','View patients','View patient profiles and details.',1,'patient_management',NULL,NULL,NULL,NULL,NULL),('role_create','Create roles','Create roles.',2,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_deactivate','Deactivate roles','Deactivate roles.',4,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_edit','Edit roles','Edit existing roles.',3,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_view','View roles','View roles and their permissions.',1,'role_management',NULL,NULL,NULL,NULL,NULL),('sms_config_edit','Edit SMS configuration','Edit SMS configuration settings.',2,'sms_settings','[\"sms_config_view\"]',NULL,NULL,NULL,NULL),('sms_config_view','View SMS configuration','View SMS configuration settings.',1,'sms_settings',NULL,NULL,NULL,NULL,NULL),('sms_template_create','Create SMS templates','Create new SMS templates.',4,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_edit','Edit SMS templates','Edit existing SMS templates.',5,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_view','View SMS templates','View SMS templates.',3,'sms_settings',NULL,NULL,NULL,NULL,NULL),('staff_create','Create staff','Create staff profiles.',2,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_deactivate','Deactivate staff','Deactivate staff profiles.',4,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_edit','Edit staff','Edit staff profiles.',3,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_view','View staff','View staff profiles.',1,'staff_management',NULL,NULL,NULL,NULL,NULL),('whatsapp_config_edit','Edit WhatsApp configuration','Edit WhatsApp configuration settings.',2,'whatsapp_settings','[\"whatsapp_config_view\"]',NULL,NULL,NULL,NULL),('whatsapp_config_view','View WhatsApp configuration','View WhatsApp configuration settings.',1,'whatsapp_settings',NULL,NULL,NULL,NULL,NULL),('whatsapp_template_create','Create WhatsApp templates','Create new WhatsApp templates.',4,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_edit','Edit WhatsApp templates','Edit existing WhatsApp templates.',5,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_view','View WhatsApp templates','View WhatsApp templates.',3,'whatsapp_settings',NULL,NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permission_group`
--

DROP TABLE IF EXISTS `permission_group`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission_group` (
  `permission_group_id` varchar(50) DEFAULT NULL,
  `prmg_name` varchar(100) DEFAULT NULL,
  `prmg_display_order` int DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permission_group`
--

LOCK TABLES `permission_group` WRITE;
/*!40000 ALTER TABLE `permission_group` DISABLE KEYS */;
INSERT INTO `permission_group` VALUES ('patient_management','Patient management',10,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('online_appointments','Online appointments',20,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('staff_management','Staff management',30,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('role_management','Role management',40,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('facility_settings','Facility settings',50,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('email_settings','Email settings & templates',60,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('sms_settings','SMS settings & templates',70,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('whatsapp_settings','WhatsApp settings & templates',80,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `permission_group` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prescription_details`
--

DROP TABLE IF EXISTS `prescription_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prescription_details` (
  `prescription_details_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `visit_id` int DEFAULT NULL,
  `note_id` int DEFAULT NULL,
  `pres_med_name` varchar(255) DEFAULT NULL,
  `pres_dose` varchar(100) DEFAULT NULL,
  `pres_frequency` varchar(100) DEFAULT NULL,
  `pres_duration` varchar(100) DEFAULT NULL,
  `pres_instructions` text,
  `pres_url` text,
  `pres_meal_timing` varchar(20) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`prescription_details_id`),
  KEY `prescription_details_facility_staff_facility_staff_id` (`doctor_id`),
  KEY `prescription_details_facility_staff_createdby` (`created_by`),
  KEY `prescription_details_facility_staff_updatedby` (`updated_by`),
  KEY `fk_prescription_details_patient` (`patient_id`),
  KEY `fk_prescription_details_facility_branch` (`branch_id`),
  CONSTRAINT `fk_prescription_details_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_prescription_details_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`),
  CONSTRAINT `prescription_details_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `prescription_details_facility_staff_facility_staff_id` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `prescription_details_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prescription_details`
--

LOCK TABLES `prescription_details` WRITE;
/*!40000 ALTER TABLE `prescription_details` DISABLE KEYS */;
/*!40000 ALTER TABLE `prescription_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_type_permission`
--

DROP TABLE IF EXISTS `role_type_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_type_permission` (
  `role_type_permission_id` int NOT NULL AUTO_INCREMENT,
  `srtp_role_type` varchar(100) DEFAULT NULL,
  `permission_id` varchar(100) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`role_type_permission_id`),
  KEY `fk_role_type_permission_permission` (`permission_id`),
  KEY `role_type_permission_facility_staff_createdby` (`created_by`),
  KEY `role_type_permission_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `fk_role_type_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`permission_id`),
  CONSTRAINT `role_type_permission_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `role_type_permission_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_type_permission`
--

LOCK TABLES `role_type_permission` WRITE;
/*!40000 ALTER TABLE `role_type_permission` DISABLE KEYS */;
INSERT INTO `role_type_permission` VALUES (1,'admin','email_config_edit',NULL,NULL,NULL,NULL),(2,'admin','email_config_view',NULL,NULL,NULL,NULL),(3,'admin','email_template_create',NULL,NULL,NULL,NULL),(4,'admin','email_template_edit',NULL,NULL,NULL,NULL),(5,'admin','email_template_view',NULL,NULL,NULL,NULL),(6,'admin','facility_settings_edit',NULL,NULL,NULL,NULL),(7,'admin','facility_settings_view',NULL,NULL,NULL,NULL),(8,'admin','online_appointments_cancel',NULL,NULL,NULL,NULL),(9,'admin','online_appointments_create',NULL,NULL,NULL,NULL),(10,'admin','online_appointments_edit',NULL,NULL,NULL,NULL),(11,'admin','online_appointments_reschedule',NULL,NULL,NULL,NULL),(12,'admin','online_appointments_view',NULL,NULL,NULL,NULL),(13,'admin','patient_create',NULL,NULL,NULL,NULL),(14,'admin','patient_deactivate',NULL,NULL,NULL,NULL),(15,'admin','patient_edit',NULL,NULL,NULL,NULL),(16,'admin','patient_view',NULL,NULL,NULL,NULL),(17,'admin','role_create',NULL,NULL,NULL,NULL),(18,'admin','role_deactivate',NULL,NULL,NULL,NULL),(19,'admin','role_edit',NULL,NULL,NULL,NULL),(20,'admin','role_view',NULL,NULL,NULL,NULL),(21,'admin','sms_config_edit',NULL,NULL,NULL,NULL),(22,'admin','sms_config_view',NULL,NULL,NULL,NULL),(23,'admin','sms_template_create',NULL,NULL,NULL,NULL),(24,'admin','sms_template_edit',NULL,NULL,NULL,NULL),(25,'admin','sms_template_view',NULL,NULL,NULL,NULL),(26,'admin','staff_create',NULL,NULL,NULL,NULL),(27,'admin','staff_deactivate',NULL,NULL,NULL,NULL),(28,'admin','staff_edit',NULL,NULL,NULL,NULL),(29,'admin','staff_view',NULL,NULL,NULL,NULL),(30,'admin','whatsapp_config_edit',NULL,NULL,NULL,NULL),(31,'admin','whatsapp_config_view',NULL,NULL,NULL,NULL),(32,'admin','whatsapp_template_create',NULL,NULL,NULL,NULL),(33,'admin','whatsapp_template_edit',NULL,NULL,NULL,NULL),(34,'admin','whatsapp_template_view',NULL,NULL,NULL,NULL),(35,'front_desk','email_config_edit',NULL,NULL,NULL,NULL),(36,'front_desk','email_config_view',NULL,NULL,NULL,NULL),(37,'front_desk','email_template_create',NULL,NULL,NULL,NULL),(38,'front_desk','email_template_edit',NULL,NULL,NULL,NULL),(39,'front_desk','email_template_view',NULL,NULL,NULL,NULL),(40,'front_desk','facility_settings_edit',NULL,NULL,NULL,NULL),(41,'front_desk','facility_settings_view',NULL,NULL,NULL,NULL),(42,'front_desk','online_appointments_cancel',NULL,NULL,NULL,NULL),(43,'front_desk','online_appointments_create',NULL,NULL,NULL,NULL),(44,'front_desk','online_appointments_edit',NULL,NULL,NULL,NULL),(45,'front_desk','online_appointments_reschedule',NULL,NULL,NULL,NULL),(46,'front_desk','online_appointments_view',NULL,NULL,NULL,NULL),(47,'front_desk','patient_create',NULL,NULL,NULL,NULL),(48,'front_desk','patient_deactivate',NULL,NULL,NULL,NULL),(49,'front_desk','patient_edit',NULL,NULL,NULL,NULL),(50,'front_desk','patient_view',NULL,NULL,NULL,NULL),(51,'front_desk','role_create',NULL,NULL,NULL,NULL),(52,'front_desk','role_deactivate',NULL,NULL,NULL,NULL),(53,'front_desk','role_edit',NULL,NULL,NULL,NULL),(54,'front_desk','role_view',NULL,NULL,NULL,NULL),(55,'front_desk','sms_config_edit',NULL,NULL,NULL,NULL),(56,'front_desk','sms_config_view',NULL,NULL,NULL,NULL),(57,'front_desk','sms_template_create',NULL,NULL,NULL,NULL),(58,'front_desk','sms_template_edit',NULL,NULL,NULL,NULL),(59,'front_desk','sms_template_view',NULL,NULL,NULL,NULL),(60,'front_desk','staff_create',NULL,NULL,NULL,NULL),(61,'front_desk','staff_deactivate',NULL,NULL,NULL,NULL),(62,'front_desk','staff_edit',NULL,NULL,NULL,NULL),(63,'front_desk','staff_view',NULL,NULL,NULL,NULL),(64,'front_desk','whatsapp_config_edit',NULL,NULL,NULL,NULL),(65,'front_desk','whatsapp_config_view',NULL,NULL,NULL,NULL),(66,'front_desk','whatsapp_template_create',NULL,NULL,NULL,NULL),(67,'front_desk','whatsapp_template_edit',NULL,NULL,NULL,NULL),(68,'front_desk','whatsapp_template_view',NULL,NULL,NULL,NULL),(69,'doctor','patient_view',NULL,NULL,NULL,NULL),(70,'doctor','patient_create',NULL,NULL,NULL,NULL),(71,'doctor','patient_edit',NULL,NULL,NULL,NULL),(72,'doctor','patient_deactivate',NULL,NULL,NULL,NULL),(73,'doctor','online_appointments_view',NULL,NULL,NULL,NULL),(74,'doctor','online_appointments_create',NULL,NULL,NULL,NULL),(75,'doctor','online_appointments_edit',NULL,NULL,NULL,NULL),(76,'doctor','online_appointments_reschedule',NULL,NULL,NULL,NULL),(77,'doctor','online_appointments_cancel',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `role_type_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sms_template`
--

DROP TABLE IF EXISTS `sms_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_template` (
  `sms_template_id` int NOT NULL,
  `facility_id` int DEFAULT NULL,
  `notification_channel_master_id` int DEFAULT NULL,
  `sstp_body_text` text,
  `sstp_placeholders` json DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`sms_template_id`),
  KEY `sms_template_facility` (`facility_id`),
  KEY `sms_template_facility_staff_createdby` (`created_by`),
  KEY `sms_template_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `sms_template_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `sms_template_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `sms_template_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sms_template`
--

LOCK TABLES `sms_template` WRITE;
/*!40000 ALTER TABLE `sms_template` DISABLE KEYS */;
/*!40000 ALTER TABLE `sms_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `staff_role`
--

DROP TABLE IF EXISTS `staff_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_role` (
  `facility_id` int NOT NULL,
  `branch_id` int DEFAULT NULL,
  `staff_role_id` int NOT NULL AUTO_INCREMENT,
  `srol_role_name` varchar(50) DEFAULT NULL,
  `srol_role_description` text,
  `srol_type` varchar(50) DEFAULT NULL,
  `srol_is_default` varchar(45) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`staff_role_id`),
  KEY `fk_staff_role_facility_branch` (`branch_id`),
  KEY `staff_role_facility_staff_createdby` (`created_by`),
  KEY `staff_role_facility_staff_updatedby` (`updated_by`),
  KEY `staff_role_facility` (`facility_id`),
  CONSTRAINT `fk_staff_role_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `staff_role_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `staff_role_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `staff_role_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_role`
--

LOCK TABLES `staff_role` WRITE;
/*!40000 ALTER TABLE `staff_role` DISABLE KEYS */;
INSERT INTO `staff_role` VALUES (1,1,1,'Administrator',NULL,'admin','1',1,NULL,NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05'),(1,1,2,'Doctor',NULL,'doctor','1',1,NULL,NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05'),(1,1,3,'Front Desk',NULL,'front_desk','1',1,NULL,NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05');
/*!40000 ALTER TABLE `staff_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `staff_role_permission`
--

DROP TABLE IF EXISTS `staff_role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_role_permission` (
  `staff_role_permission_id` bigint NOT NULL AUTO_INCREMENT,
  `staff_role_id` int DEFAULT NULL,
  `permission_id` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`staff_role_permission_id`),
  UNIQUE KEY `uk_staff_role_permission` (`staff_role_id`,`permission_id`),
  KEY `idx_staff_role_permission_role` (`staff_role_id`),
  KEY `idx_staff_role_permission_permission` (`permission_id`),
  CONSTRAINT `fk_staff_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`permission_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_staff_role_permission_staff_role` FOREIGN KEY (`staff_role_id`) REFERENCES `staff_role` (`staff_role_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_role_permission`
--

LOCK TABLES `staff_role_permission` WRITE;
/*!40000 ALTER TABLE `staff_role_permission` DISABLE KEYS */;
INSERT INTO `staff_role_permission` VALUES (1,1,'email_config_edit',NULL),(2,1,'email_config_view',NULL),(3,1,'email_template_create',NULL),(4,1,'email_template_edit',NULL),(5,1,'email_template_view',NULL),(6,1,'facility_settings_edit',NULL),(7,1,'facility_settings_view',NULL),(8,1,'online_appointments_cancel',NULL),(9,1,'online_appointments_create',NULL),(10,1,'online_appointments_edit',NULL),(11,1,'online_appointments_reschedule',NULL),(12,1,'online_appointments_view',NULL),(13,1,'patient_create',NULL),(14,1,'patient_deactivate',NULL),(15,1,'patient_edit',NULL),(16,1,'patient_view',NULL),(17,1,'role_create',NULL),(18,1,'role_deactivate',NULL),(19,1,'role_edit',NULL),(20,1,'role_view',NULL),(21,1,'sms_config_edit',NULL),(22,1,'sms_config_view',NULL),(23,1,'sms_template_create',NULL),(24,1,'sms_template_edit',NULL),(25,1,'sms_template_view',NULL),(26,1,'staff_create',NULL),(27,1,'staff_deactivate',NULL),(28,1,'staff_edit',NULL),(29,1,'staff_view',NULL),(30,1,'whatsapp_config_edit',NULL),(31,1,'whatsapp_config_view',NULL),(32,1,'whatsapp_template_create',NULL),(33,1,'whatsapp_template_edit',NULL),(34,1,'whatsapp_template_view',NULL),(35,2,'patient_view',NULL),(36,2,'patient_create',NULL),(37,2,'patient_edit',NULL),(38,2,'patient_deactivate',NULL),(39,2,'online_appointments_view',NULL),(40,2,'online_appointments_create',NULL),(41,2,'online_appointments_edit',NULL),(42,2,'online_appointments_reschedule',NULL),(43,2,'online_appointments_cancel',NULL),(44,3,'email_config_edit',NULL),(45,3,'email_config_view',NULL),(46,3,'email_template_create',NULL),(47,3,'email_template_edit',NULL),(48,3,'email_template_view',NULL),(49,3,'facility_settings_edit',NULL),(50,3,'facility_settings_view',NULL),(51,3,'online_appointments_cancel',NULL),(52,3,'online_appointments_create',NULL),(53,3,'online_appointments_edit',NULL),(54,3,'online_appointments_reschedule',NULL),(55,3,'online_appointments_view',NULL),(56,3,'patient_create',NULL),(57,3,'patient_deactivate',NULL),(58,3,'patient_edit',NULL),(59,3,'patient_view',NULL),(60,3,'role_create',NULL),(61,3,'role_deactivate',NULL),(62,3,'role_edit',NULL),(63,3,'role_view',NULL),(64,3,'sms_config_edit',NULL),(65,3,'sms_config_view',NULL),(66,3,'sms_template_create',NULL),(67,3,'sms_template_edit',NULL),(68,3,'sms_template_view',NULL),(69,3,'staff_create',NULL),(70,3,'staff_deactivate',NULL),(71,3,'staff_edit',NULL),(72,3,'staff_view',NULL),(73,3,'whatsapp_config_edit',NULL),(74,3,'whatsapp_config_view',NULL),(75,3,'whatsapp_template_create',NULL),(76,3,'whatsapp_template_edit',NULL),(77,3,'whatsapp_template_view',NULL);
/*!40000 ALTER TABLE `staff_role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `visit_history`
--

DROP TABLE IF EXISTS `visit_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `visit_history` (
  `visit_history_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `vhis_consultation_mode` enum('Online','Offline') DEFAULT NULL,
  `vhis_visit_category` varchar(50) DEFAULT NULL,
  `vhis_visit_id` int DEFAULT NULL,
  `vhis_visit_date` date DEFAULT NULL,
  `appointment_id` int DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `current_pregnancy_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `vhis_patient_status` varchar(100) DEFAULT NULL,
  `vhis_complaints` text,
  `vhis_symptoms` text,
  `vhis_diagnosis` text,
  `vhis_risks` text,
  `vhis_plan_of_mgmt` text,
  `vhis_doctor_private_notes` text,
  `vhis_followup_date` date DEFAULT NULL,
  `vhis_payment_amount` decimal(10,2) DEFAULT NULL,
  `vhis_payment_status` text,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`visit_history_id`),
  KEY `visit_history_facility_staff_facility_staff_id` (`doctor_id`),
  KEY `visit_history_facility_staff_createdby` (`created_by`),
  KEY `visit_history_facility_staff_updatedby` (`updated_by`),
  KEY `fk_visit_history_patient` (`patient_id`),
  KEY `fk_visit_history_facility_branch` (`branch_id`),
  CONSTRAINT `fk_visit_history_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_visit_history_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`),
  CONSTRAINT `visit_history_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `visit_history_facility_staff_facility_staff_id` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `visit_history_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `visit_history`
--

LOCK TABLES `visit_history` WRITE;
/*!40000 ALTER TABLE `visit_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `visit_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `webpage`
--

DROP TABLE IF EXISTS `webpage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `webpage` (
  `webpage_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` int NOT NULL,
  `webpage_slug` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `subtitle` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  PRIMARY KEY (`webpage_id`),
  KEY `idx_facility_id` (`facility_id`),
  KEY `idx_webpage_slug` (`webpage_slug`),
  CONSTRAINT `fk_webpage_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `webpage`
--

LOCK TABLES `webpage` WRITE;
/*!40000 ALTER TABLE `webpage` DISABLE KEYS */;
INSERT INTO `webpage` VALUES (1,1,'about-us','About Us',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(2,1,'refund-policy','Refund Policy',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(3,1,'contact-us','Contact Us',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(4,1,'terms-of-service','Terms of Service',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(5,1,'privacy-policy','Privacy Policy',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL);
/*!40000 ALTER TABLE `webpage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_template`
--

DROP TABLE IF EXISTS `whatsapp_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `whatsapp_template` (
  `whatsapp_template_id` int NOT NULL,
  `facility_id` int DEFAULT NULL,
  `notification_channel_master_id` int DEFAULT NULL,
  `whtp_body_text` text,
  `whtp_placeholders` json DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`whatsapp_template_id`),
  KEY `whatsapp_template_facility` (`facility_id`),
  KEY `whatsapp_template_facility_staff_createdby` (`created_by`),
  KEY `whatsapp_template_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `whatsapp_template_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `whatsapp_template_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `whatsapp_template_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_template`
--

LOCK TABLES `whatsapp_template` WRITE;
/*!40000 ALTER TABLE `whatsapp_template` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_template` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-16 19:44:30
