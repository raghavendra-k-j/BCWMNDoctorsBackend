-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: aryamba_clinical_management_dev
-- ------------------------------------------------------
-- Server version	8.4.5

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
  `appointment_id` int NOT NULL AUTO_INCREMENT,
  `branch_id` int DEFAULT NULL,
  `apts_code` text,
  `patient_id` bigint DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `apts_uid` varchar(32) DEFAULT NULL,
  `doctor_timeslots_id` int DEFAULT NULL,
  `apts_date` date DEFAULT NULL,
  `apts_start` time DEFAULT NULL,
  `apts_end` time DEFAULT NULL,
  `apts_consultation_type` text,
  `apts_status` varchar(10) DEFAULT NULL,
  `apts_reason_for_visit` text,
  `apts_fee_collected` varchar(10) DEFAULT NULL,
  `apts_discount` int DEFAULT NULL,
  `apts_payment_status` text,
  `apts_payment_reference` text,
  `apts_meeting_link` text,
  `apts_meeting_id` tinytext,
  `apts_access_token` text,
  `apts_meeting_expiry` datetime DEFAULT NULL,
  `apts_symptoms` varchar(50) DEFAULT NULL,
  `apts_total_amount` decimal(10,2) DEFAULT NULL,
  `apts_notes` text,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_id`),
  KEY `fk_appointment_facility_branch` (`branch_id`),
  KEY `fk_appointment_facility_staff` (`doctor_id`),
  KEY `fk_appointment_doctor_timeslots` (`doctor_timeslots_id`),
  KEY `fk_appointment_patient` (`patient_id`),
  KEY `appointment_facility_staff_createdby` (`created_by`),
  KEY `appointment_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `appointment_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `appointment_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_appointment_doctor_timeslots` FOREIGN KEY (`doctor_timeslots_id`) REFERENCES `doctor_timeslots` (`doctor_timeslots_id`),
  CONSTRAINT `fk_appointment_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `fk_appointment_facility_staff` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_appointment_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment`
--

LOCK TABLES `appointment` WRITE;
/*!40000 ALTER TABLE `appointment` DISABLE KEYS */;
INSERT INTO `appointment` VALUES (4,NULL,'APPT-20251128170323',1001202511271,2,'7183d6b49bd64d75857f6e03bdf90d1c',1,NULL,NULL,NULL,'801','CONFIRMED','string',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'string',1.00,NULL,NULL,NULL,NULL,NULL,1,'2025-11-28 17:03:23',NULL,'2025-12-01 21:54:36'),(5,NULL,'APPT-20251205110719',1001202511271,2,'f5d6b87bb6f44f27855a63fa3e9f157f',971,NULL,NULL,NULL,'gynecology','DRAFT','dsfsfsdfsdf',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'sdfsdffsdf',100.00,NULL,NULL,NULL,NULL,NULL,1,'2025-12-05 11:07:19',NULL,'2025-12-05 11:07:19');
/*!40000 ALTER TABLE `appointment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_meetings`
--

DROP TABLE IF EXISTS `appointment_meetings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_meetings` (
  `branch_id` int DEFAULT NULL,
  `appointment_meetings_id` int NOT NULL,
  `appointment_id` int DEFAULT NULL,
  `aptm_meeting_url` text,
  `aptm_access_token` text,
  `aptm_meeting_start_scheduled` datetime DEFAULT NULL,
  `aptm_meeting_start_actual` datetime DEFAULT NULL,
  `aptm_meeting_end_actual` datetime DEFAULT NULL,
  `aptm_meeting_status` text,
  `aptm_meeting_duration` int DEFAULT NULL,
  `aptm_meeting_expiry` datetime DEFAULT NULL,
  `aptm_closed_by` text,
  `aptm_closure_reason` text,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_meetings_id`),
  KEY `appointment_meetings_facility_branch` (`branch_id`),
  KEY `appointment_meetings_appointment` (`appointment_id`),
  KEY `appointment_meetings_facility_staff_createdby` (`created_by`),
  KEY `appointment_meetings_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `appointment_meetings_appointment` FOREIGN KEY (`appointment_id`) REFERENCES `appointment` (`appointment_id`),
  CONSTRAINT `appointment_meetings_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `appointment_meetings_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `appointment_meetings_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_meetings`
--

LOCK TABLES `appointment_meetings` WRITE;
/*!40000 ALTER TABLE `appointment_meetings` DISABLE KEYS */;
/*!40000 ALTER TABLE `appointment_meetings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointment_notifications`
--

DROP TABLE IF EXISTS `appointment_notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointment_notifications` (
  `branch_id` int DEFAULT NULL,
  `appointment_notification_id` int NOT NULL,
  `appointment_id` int DEFAULT NULL,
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
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_notification_id`),
  KEY `appointment_notifications_facility_branch` (`branch_id`),
  KEY `appointment_notifications_appointment` (`appointment_id`),
  KEY `appointment_notifications_facility_staff_createdby` (`created_by`),
  KEY `appointment_notifications_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `appointment_notifications_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `appointment_notifications_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `appointment_notifications_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_appointment_notifications_appointment` FOREIGN KEY (`appointment_id`) REFERENCES `appointment` (`appointment_id`)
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
  `branch_id` int DEFAULT NULL,
  `appointment_payments_id` int NOT NULL AUTO_INCREMENT,
  `appointment_id` int DEFAULT NULL,
  `appt_payment_uid` varchar(32) DEFAULT NULL,
  `appy_payment_reference` text,
  `appy_payment_mode` text,
  `appy_type` varchar(20) DEFAULT NULL,
  `appy_payment_amount` decimal(10,2) DEFAULT NULL,
  `appy_payment_status` text,
  `appy_payment_transactionat` datetime DEFAULT NULL,
  `appy_refund_reference` text,
  `appy_refund_amount` decimal(10,2) DEFAULT NULL,
  `appy_refund_reason` text,
  `appy_refund_status` text,
  `appy_refund_status_failedreason` text,
  `appy_refund_transactionat` datetime DEFAULT NULL,
  `version` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_payments_id`),
  KEY `fk_appointment_payment_facility_branch` (`branch_id`),
  KEY `fk_appointment_payment_appointment` (`appointment_id`),
  KEY `appointment_payment_facility_staff_createdby` (`created_by`),
  KEY `appointment_payment_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `appointment_payment_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `appointment_payment_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_appointment_payment_appointment` FOREIGN KEY (`appointment_id`) REFERENCES `appointment` (`appointment_id`),
  CONSTRAINT `fk_appointment_payment_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_payment`
--

LOCK TABLES `appointment_payment` WRITE;
/*!40000 ALTER TABLE `appointment_payment` DISABLE KEYS */;
INSERT INTO `appointment_payment` VALUES (NULL,1,4,'d9286053a3a0423581be3c3571f413b6','order_Rl93K0T0JvNJ1w',NULL,NULL,1.00,'INITIATED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,1,'2025-11-28 17:03:24',NULL,'2025-11-28 17:03:25'),(NULL,2,5,'6456103c2e3a4590a62e2a59424c4e7c','order_Rnoj3dNsWCMvuN',NULL,NULL,100.00,'INITIATED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,1,'2025-12-05 11:07:19',NULL,'2025-12-05 11:07:21');
/*!40000 ALTER TABLE `appointment_payment` ENABLE KEYS */;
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
INSERT INTO `appointment_type_master` VALUES (801,'Default Consultation',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `appointment_type_master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appt_meeting`
--

DROP TABLE IF EXISTS `appt_meeting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appt_meeting` (
  `appt_meeting_id` int NOT NULL AUTO_INCREMENT,
  `appt_id` int NOT NULL,
  `doctor_link` varchar(255) DEFAULT NULL,
  `co_host_link` varchar(255) DEFAULT NULL,
  `patient_link` varchar(255) DEFAULT NULL,
  `co_participant_link` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`appt_meeting_id`),
  UNIQUE KEY `uk_appt_meeting_appt_id` (`appt_id`),
  KEY `idx_appt_meeting_appt_id` (`appt_id`),
  CONSTRAINT `fk_appt_meeting_appointment` FOREIGN KEY (`appt_id`) REFERENCES `appointment` (`appointment_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appt_meeting`
--

LOCK TABLES `appt_meeting` WRITE;
/*!40000 ALTER TABLE `appt_meeting` DISABLE KEYS */;
INSERT INTO `appt_meeting` VALUES (1,4,'c4003b23253b4ca1ba5f38b1bb8a7db6','c4003b23253b4ca1ba5f38b1bb8a7db7','40f4d6d3b98a4b35a16cc3bfa1c2cded','40f4d6d3b98a4b35a16cc3bfa1c2cdee','2025-12-01 21:54:36','2025-12-01 21:54:36');
/*!40000 ALTER TABLE `appt_meeting` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (13,'staff_role',NULL,'srol_role_name','4007','Specialist','Specialist b','admin',NULL,NULL,NULL,NULL),(14,'staff_role',NULL,'srol_role_description','4007','Specialist doctor','Specialist doctor nnn','admin',NULL,NULL,NULL,NULL),(15,'staff_role',NULL,'updated_at','4007','2025-11-27T17:09:10','2025-11-27T17:09:56.929659700','admin',NULL,NULL,NULL,NULL),(16,'doctor_details',NULL,'ddet_qualification','2',NULL,'MD','admin',NULL,NULL,NULL,NULL),(17,'patient',NULL,'pati_occupation','1001202511271',NULL,'House wife','admin',NULL,NULL,NULL,NULL),(18,'patient',NULL,'updated_at','1001202511271','2025-11-27T17:13:34','2025-11-27T17:36:09.564404600','admin',NULL,NULL,NULL,NULL),(23,'patient',NULL,'pati_profile_picture_url','1001202511271',NULL,'data/patient-profile-pictures/bfdf9b4cc01e4f238048659924ad8825.png','admin',NULL,NULL,NULL,NULL),(24,'patient',NULL,'updated_at','1001202511271','2025-11-27T17:36:10','2025-11-29T08:42:02.695487700','admin',NULL,NULL,NULL,NULL),(25,'patient',NULL,'pati_profile_picture_url','1001202511271','data/patient-profile-pictures/bfdf9b4cc01e4f238048659924ad8825.png',NULL,'admin',NULL,NULL,NULL,NULL),(26,'patient',NULL,'updated_at','1001202511271','2025-11-29T08:42:03','2025-11-29T08:51:51.270895300','admin',NULL,NULL,NULL,NULL),(27,'patient',NULL,'pati_profile_picture_url','1001202511271',NULL,'data/patient-profile-pictures/271bec3077004e9bb6ae1207e82eccc7.png','admin',NULL,NULL,NULL,NULL),(28,'patient',NULL,'updated_at','1001202511271','2025-11-29T08:51:51','2025-11-29T08:53:23.058577400','admin',NULL,NULL,NULL,NULL),(29,'patient',NULL,'pati_profile_picture_url','1001202511271','data/patient-profile-pictures/271bec3077004e9bb6ae1207e82eccc7.png',NULL,'admin',NULL,NULL,NULL,NULL),(30,'patient',NULL,'updated_at','1001202511271','2025-11-29T08:53:23','2025-11-29T08:53:33.390460400','admin',NULL,NULL,NULL,NULL),(31,'patient',NULL,'pati_profile_picture_url','1001202511271',NULL,'data/patient-profile-pictures/e57327cac14b4e6094992378de13e945.jpg','admin',NULL,NULL,NULL,NULL),(32,'patient',NULL,'updated_at','1001202511271','2025-11-29T08:53:33','2025-11-29T08:56:20.805413800','admin',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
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
  `patient_id` int DEFAULT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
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
  `doctor_availability_id` int NOT NULL,
  `doctor_id` int DEFAULT NULL,
  `davl_consultation_type` text,
  `davl_day_of_week` text,
  `davl_start_time` time DEFAULT NULL,
  `davl_end_time` time DEFAULT NULL,
  `davl_slot_duration` int DEFAULT NULL,
  `davl_buffer_time` int DEFAULT NULL,
  `davl_break_slots` text,
  `davl_effective_from` date DEFAULT NULL,
  `davl_effective_to` date DEFAULT NULL,
  `davl_is_recurring` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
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
  `doctor_consultation_fee_id` int NOT NULL AUTO_INCREMENT,
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `doctor_id` int DEFAULT NULL,
  `appointment_type_master_id` int DEFAULT NULL,
  `dcnf_fee_amount` int DEFAULT NULL,
  `dcnf_currency` varchar(50) DEFAULT NULL,
  `dcnf_effective_from` date DEFAULT NULL,
  `dcnf_effective_date` date DEFAULT NULL,
  `dcnf_remarks` varchar(200) DEFAULT NULL,
  `display_order` int DEFAULT NULL,
  `fee_type` varchar(50) DEFAULT NULL,
  `is_custom` tinyint(1) DEFAULT NULL,
  `min_amount` decimal(10,2) DEFAULT NULL,
  `max_amount` decimal(10,2) DEFAULT NULL,
  `is_default` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_consultation_fee_id`),
  KEY `fk_doctor_consultation_fee_facility` (`facility_id`),
  KEY `fk_doctor_consultation_fee_appointment_type_master` (`appointment_type_master_id`),
  KEY `doctor_consultation_fee_facility_staff_createdby` (`created_by`),
  KEY `doctor_consultation_fee_facility_staff_updatedby` (`updated_by`),
  KEY `fk_doctor_consultation_fee_facility_branch` (`branch_id`),
  CONSTRAINT `doctor_consultation_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_consultation_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_doctor_consultation_fee_appointment_type_master` FOREIGN KEY (`appointment_type_master_id`) REFERENCES `appointment_type_master` (`appointment_type_master_id`),
  CONSTRAINT `fk_doctor_consultation_fee_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `fk_doctor_consultation_fee_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=705 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_consultation_fee`
--

LOCK TABLES `doctor_consultation_fee` WRITE;
/*!40000 ALTER TABLE `doctor_consultation_fee` DISABLE KEYS */;
INSERT INTO `doctor_consultation_fee` VALUES (701,1001,2001,2,801,500,NULL,NULL,NULL,NULL,NULL,'Default Consulation Fee',NULL,NULL,NULL,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(703,1001,2001,2,801,300,NULL,NULL,NULL,NULL,NULL,'Follow Up',NULL,NULL,NULL,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(704,1001,2001,2,801,0,NULL,NULL,NULL,NULL,NULL,'Custom',1,0.00,1000.00,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL);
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
INSERT INTO `doctor_details` VALUES (NULL,NULL,2,NULL,'MD',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,'2025-11-27 17:11:24',1,'2025-11-27 17:11:39');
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
  `dnwd_leave_date` text,
  `dnwd_from_datetime` datetime DEFAULT NULL,
  `dnwd_to_datetime` datetime DEFAULT NULL,
  `dnwd_description` time DEFAULT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=601 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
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
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `doctor_timeslots_id` int NOT NULL AUTO_INCREMENT,
  `doctor_availability_Id` int DEFAULT NULL,
  `doctor_id` text,
  `dtsl_slot_date` text,
  `dtsl_slot_starts_at` datetime DEFAULT NULL,
  `dtsl_slot_ends_at` datetime DEFAULT NULL,
  `dtsl_is_booked` int DEFAULT NULL,
  `dtsl_booked_by` text,
  `dtsl_booking_date` text,
  `dtsl_status` enum('Booked','Available','On Hold','Unavailable') DEFAULT NULL,
  `version` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` int DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_timeslots_id`),
  KEY `doctor_timeslots_facility` (`facility_id`),
  KEY `doctor_timeslots_facility_branch` (`branch_id`),
  KEY `doctor_timeslots_fee_facility_staff_createdby` (`created_by`),
  KEY `doctor_timeslots_fee_facility_staff_updatedby` (`updated_by`),
  KEY `fk_doctor_timeslots_doctor_availability` (`doctor_availability_Id`),
  CONSTRAINT `doctor_timeslots_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `doctor_timeslots_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `doctor_timeslots_fee_facility_staff_createdby` FOREIGN KEY (`created_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `doctor_timeslots_fee_facility_staff_updatedby` FOREIGN KEY (`updated_by`) REFERENCES `facility_staff` (`facility_staff_id`),
  CONSTRAINT `fk_doctor_timeslots_doctor_availability` FOREIGN KEY (`doctor_availability_Id`) REFERENCES `doctor_availability` (`doctor_availability_id`)
) ENGINE=InnoDB AUTO_INCREMENT=976 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_timeslots`
--

LOCK TABLES `doctor_timeslots` WRITE;
/*!40000 ALTER TABLE `doctor_timeslots` DISABLE KEYS */;
INSERT INTO `doctor_timeslots` VALUES (1001,2001,1,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,2,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,3,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,4,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,5,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,6,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,7,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,8,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,9,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,10,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,11,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,12,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,13,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,14,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,15,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,16,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,17,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,18,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,19,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,20,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,21,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,22,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,23,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,24,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,25,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,26,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,27,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,28,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,29,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,30,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,31,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,32,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,33,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,34,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,35,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,36,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,37,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,38,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,39,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,40,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,41,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,42,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,43,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,44,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,45,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,46,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,47,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,48,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,49,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,50,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,51,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,52,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,53,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,54,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,55,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,56,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,57,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,58,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,59,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,60,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,61,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,62,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,63,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,64,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,65,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,66,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,67,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,68,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,69,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,70,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,71,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,72,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,73,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,74,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,75,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,76,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,77,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,78,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,79,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,80,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,81,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,82,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,83,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,84,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,85,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,86,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,87,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,88,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,89,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,90,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,91,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,92,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,93,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,94,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,95,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,96,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,97,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,98,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,99,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,100,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,101,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,102,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,103,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,104,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,105,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,106,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,107,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,108,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,109,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,110,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,111,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,112,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,113,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,114,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,115,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,116,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,117,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,118,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,119,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,120,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,121,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,122,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,123,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,124,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,125,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,126,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,127,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,128,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,129,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,130,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,131,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,132,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,133,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,134,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,135,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,136,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,137,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,138,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,139,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,140,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,141,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,142,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,143,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,144,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,145,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,146,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,147,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,148,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,149,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,150,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,151,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,152,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,153,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,154,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,155,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,156,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,157,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,158,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,159,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,160,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,161,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,162,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,163,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,164,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,165,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,166,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,167,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,168,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,169,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,170,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,171,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,172,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,173,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,174,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,175,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,176,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,177,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,178,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,179,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,180,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,181,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,182,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,183,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,184,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,185,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,186,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,187,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,188,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,189,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,190,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,191,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,192,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,193,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,194,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,195,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,196,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,197,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,198,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,199,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,200,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,201,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,202,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,203,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,204,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,205,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,206,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,207,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,208,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,209,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,210,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,211,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,212,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,213,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,214,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,215,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,216,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,217,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,218,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,219,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,220,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,221,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,222,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,223,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,224,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,225,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,226,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,227,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,228,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,229,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,230,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,231,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,232,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,233,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,234,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,235,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,236,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,237,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,238,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,239,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,240,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,241,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,242,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,243,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,244,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,245,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,246,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,247,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,248,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,249,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,250,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,251,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,252,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,253,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,254,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,255,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,256,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,257,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,258,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,259,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,260,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,261,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,262,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,263,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,264,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,265,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,266,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,267,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,268,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,269,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,270,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,271,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,272,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,273,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,274,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,275,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,276,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,277,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,278,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,279,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,280,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,281,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,282,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,283,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,284,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,285,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,286,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,287,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,288,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,289,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,290,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,291,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,292,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,293,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,294,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,295,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,296,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,297,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,298,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,299,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,300,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,301,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,302,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,303,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,304,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,305,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,306,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,307,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,308,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,309,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,310,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,311,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,312,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,313,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,314,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,315,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,316,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,317,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,318,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,319,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,320,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,321,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,322,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,323,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,324,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,325,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,326,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,327,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,328,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,329,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,330,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,331,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,332,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,333,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,334,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,335,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,336,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,337,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,338,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,339,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,340,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,341,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,342,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,343,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,344,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,345,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,346,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,347,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,348,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,349,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,350,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,351,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,352,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,353,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,354,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,355,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,356,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,357,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,358,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,359,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,360,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,361,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,362,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,363,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,364,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,365,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,366,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,367,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,368,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,369,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,370,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,371,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,372,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,373,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,374,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,375,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,376,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,377,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,378,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,379,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,380,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,381,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,382,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,383,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,384,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,385,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,386,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,387,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,388,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,389,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,390,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,391,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,392,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,393,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,394,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,395,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,396,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,397,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,398,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,399,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,400,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,401,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,402,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,403,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,404,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,405,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,406,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,407,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,408,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,409,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,410,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,411,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,412,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,413,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,414,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,415,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,416,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,417,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,418,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,419,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,420,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,421,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,422,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,423,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,424,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,425,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,426,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,427,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,428,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,429,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,430,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,431,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,432,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,433,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,434,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,435,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,436,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,437,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,438,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,439,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,440,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,441,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,442,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,443,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,444,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,445,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,446,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,447,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,448,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,449,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,450,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,451,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,452,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,453,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,454,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,455,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,456,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,457,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,458,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,459,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,460,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,461,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,462,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,463,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,464,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,465,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,466,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,467,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,468,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,469,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,470,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,471,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,472,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,473,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,474,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,475,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,476,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,477,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,478,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,479,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,480,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,481,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,482,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,483,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,484,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,485,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,486,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,487,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,488,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,489,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,490,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,491,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,492,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,493,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,494,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,495,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,496,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,497,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,498,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,499,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,500,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,501,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,502,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,503,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,504,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,505,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,506,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,507,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,508,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,509,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,510,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,511,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,512,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,513,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,514,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,515,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,516,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,517,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,518,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,519,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,520,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,521,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,522,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,523,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,524,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,525,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,526,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,527,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,528,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,529,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,530,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,531,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,532,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,533,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,534,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,535,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,536,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,537,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,538,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,539,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,540,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,541,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,542,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,543,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,544,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,545,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,546,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,547,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,548,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,549,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,550,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,551,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,552,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,553,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,554,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,555,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,556,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,557,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,558,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,559,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,560,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,561,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,562,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,563,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,564,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,565,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,566,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,567,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,568,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,569,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,570,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,571,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,572,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,573,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,574,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,575,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,576,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,577,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,578,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,579,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,580,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,581,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,582,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,583,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,584,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,585,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,586,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,587,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,588,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,589,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,590,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,591,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,592,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,593,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,594,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,595,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,596,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,597,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,598,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,599,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,600,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,601,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,602,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,603,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,604,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,605,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,606,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,607,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,608,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,609,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,610,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,611,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,612,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,613,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,614,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,615,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,616,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,617,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,618,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,619,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,620,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,621,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,622,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,623,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,624,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,625,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,626,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,627,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,628,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,629,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,630,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,631,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,632,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,633,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,634,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,635,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,636,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,637,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,638,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,639,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,640,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,641,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,642,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,643,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,644,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,645,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,646,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,647,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,648,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,649,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,650,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,651,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,652,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,653,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,654,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,655,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,656,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,657,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,658,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,659,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,660,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,661,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,662,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,663,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,664,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,665,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,666,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,667,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,668,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,669,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,670,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,671,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,672,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,673,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,674,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,675,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,676,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,677,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,678,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,679,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,680,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,681,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,682,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,683,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,684,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,685,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,686,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,687,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,688,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,689,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,690,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,691,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,692,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,693,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,694,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,695,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,696,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,697,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,698,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,699,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,700,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,701,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,702,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,703,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,704,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,705,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,706,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,707,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,708,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,709,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,710,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,711,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,712,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,713,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,714,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,715,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,716,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,717,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,718,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,719,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,720,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,721,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,722,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,723,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,724,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,725,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,726,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,727,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,728,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,729,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,730,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,731,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,732,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,733,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,734,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,735,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,736,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,737,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,738,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,739,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,740,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,741,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,742,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,743,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,744,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,745,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,746,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,747,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,748,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,749,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,750,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,751,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,752,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,753,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,754,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,755,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,756,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,757,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,758,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,759,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,760,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,761,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,762,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,763,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,764,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,765,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,766,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,767,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,768,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,769,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,770,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,771,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,772,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,773,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,774,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,775,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,776,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,777,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,778,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,779,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,780,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,781,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,782,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,783,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,784,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,785,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,786,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,787,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,788,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,789,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,790,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,791,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,792,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,793,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,794,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,795,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,796,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,797,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,798,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,799,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,800,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,801,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,802,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,803,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,804,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,805,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,806,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,807,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,808,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,809,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,810,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,811,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,812,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,813,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,814,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,815,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,816,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,817,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,818,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,819,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,820,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,821,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,822,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,823,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,824,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,825,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,826,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,827,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,828,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,829,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,830,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,831,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,832,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,833,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,834,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,835,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,836,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,837,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,838,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,839,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,840,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,841,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,842,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,843,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,844,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,845,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,846,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,847,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,848,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,849,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,850,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,851,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,852,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,853,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,854,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,855,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,856,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,857,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,858,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,859,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,860,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,861,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,862,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,863,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,864,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,865,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,866,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,867,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,868,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,869,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,870,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,871,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,872,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,873,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,874,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,875,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,876,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,877,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,878,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,879,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,880,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,881,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,882,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,883,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,884,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,885,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,886,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,887,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,888,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,889,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,890,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,891,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,892,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,893,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,894,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,895,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,896,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,897,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,898,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,899,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,900,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,901,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,902,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,903,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,904,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,905,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,906,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,907,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,908,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,909,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,910,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,911,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,912,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,913,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,914,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,915,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,916,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,917,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,918,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,919,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,920,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,921,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,922,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,923,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,924,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,925,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,926,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,927,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,928,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,929,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,930,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,931,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,932,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,933,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,934,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,935,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,936,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,937,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,938,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,939,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,940,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,941,NULL,'2',NULL,'2025-11-28 08:00:00','2025-11-28 08:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,942,NULL,'2',NULL,'2025-11-28 08:30:00','2025-11-28 09:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,943,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,944,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,945,NULL,'2',NULL,'2025-11-28 10:00:00','2025-11-28 10:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,946,NULL,'2',NULL,'2025-11-28 10:30:00','2025-11-28 11:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,947,NULL,'2',NULL,'2025-11-28 11:00:00','2025-11-28 11:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,948,NULL,'2',NULL,'2025-11-28 11:30:00','2025-11-28 12:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,949,NULL,'2',NULL,'2025-11-28 12:00:00','2025-11-28 12:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,950,NULL,'2',NULL,'2025-11-28 12:30:00','2025-11-28 13:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,951,NULL,'2',NULL,'2025-11-28 13:00:00','2025-11-28 13:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,952,NULL,'2',NULL,'2025-11-28 13:30:00','2025-11-28 14:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,953,NULL,'2',NULL,'2025-11-28 14:00:00','2025-11-28 14:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,954,NULL,'2',NULL,'2025-11-28 14:30:00','2025-11-28 15:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,955,NULL,'2',NULL,'2025-11-28 15:00:00','2025-11-28 15:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,956,NULL,'2',NULL,'2025-11-28 15:30:00','2025-11-28 16:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,957,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,958,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,959,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,960,NULL,'2',NULL,'2025-11-28 17:30:00','2025-11-28 18:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,961,NULL,'2',NULL,'2025-11-28 09:00:00','2025-11-28 09:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,962,NULL,'2',NULL,'2025-11-28 09:30:00','2025-11-28 10:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,963,NULL,'2',NULL,'2025-11-28 16:00:00','2025-11-28 16:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,964,NULL,'2',NULL,'2025-11-28 16:30:00','2025-11-28 17:00:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(1001,2001,965,NULL,'2',NULL,'2025-11-28 17:00:00','2025-11-28 17:30:00',NULL,NULL,NULL,'Available',0,NULL,NULL,NULL,NULL),(NULL,NULL,966,NULL,'2',NULL,'2025-12-04 09:00:00','2025-12-04 09:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-04 15:06:34',NULL,'2025-12-04 15:06:34'),(NULL,NULL,967,NULL,'2',NULL,'2025-12-04 09:30:00','2025-12-04 10:00:00',NULL,NULL,NULL,'Available',0,1,'2025-12-04 15:06:34',NULL,'2025-12-04 15:06:34'),(NULL,NULL,968,NULL,'2',NULL,'2025-12-04 16:00:00','2025-12-04 16:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-04 15:06:34',NULL,'2025-12-04 15:06:34'),(NULL,NULL,969,NULL,'2',NULL,'2025-12-04 16:30:00','2025-12-04 17:00:00',NULL,NULL,NULL,'Available',0,1,'2025-12-04 15:06:34',NULL,'2025-12-04 15:06:34'),(NULL,NULL,970,NULL,'2',NULL,'2025-12-04 17:00:00','2025-12-04 17:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-04 15:06:34',NULL,'2025-12-04 15:06:34'),(NULL,NULL,971,NULL,'2',NULL,'2025-12-05 09:00:00','2025-12-05 09:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-05 09:54:07',NULL,'2025-12-05 09:54:07'),(NULL,NULL,972,NULL,'2',NULL,'2025-12-05 09:30:00','2025-12-05 10:00:00',NULL,NULL,NULL,'Available',0,1,'2025-12-05 09:54:07',NULL,'2025-12-05 09:54:07'),(NULL,NULL,973,NULL,'2',NULL,'2025-12-05 16:00:00','2025-12-05 16:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-05 09:54:07',NULL,'2025-12-05 09:54:07'),(NULL,NULL,974,NULL,'2',NULL,'2025-12-05 16:30:00','2025-12-05 17:00:00',NULL,NULL,NULL,'Available',0,1,'2025-12-05 09:54:07',NULL,'2025-12-05 09:54:07'),(NULL,NULL,975,NULL,'2',NULL,'2025-12-05 17:00:00','2025-12-05 17:30:00',NULL,NULL,NULL,'Available',0,1,'2025-12-05 09:54:07',NULL,'2025-12-05 09:54:07');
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
) ENGINE=InnoDB AUTO_INCREMENT=1002 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility`
--

LOCK TABLES `facility` WRITE;
/*!40000 ALTER TABLE `facility` DISABLE KEYS */;
INSERT INTO `facility` VALUES (1000,'Dummy','Hospital','https://ik.imagekit.io/raghu/wmn-logo_G38e_vT80.png','123 MG Road','Near Metro','Bengaluru','Karnataka','560001','India','+91-9876543210','https://example.com','contact@example.com','FAC-000001',NULL,NULL,NULL,NULL,NULL,1,'2025-11-01 17:17:12',NULL,NULL,NULL,'2025-11-01 22:47:12',NULL,'2025-11-01 22:47:12'),(1001,'WMN Doctors','Hospital','https://ik.imagekit.io/raghu/wmn-logo_G38e_vT80.png','123 MG Road','Near Metro','Bengaluru','Karnataka','560001','India','+91-9876543210','https://example.com','contact@example.com','FAC-000001',NULL,NULL,NULL,NULL,NULL,1,'2025-11-01 17:17:12',NULL,NULL,NULL,'2025-11-01 22:47:12',NULL,'2025-11-01 22:47:12');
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
  `branch_id` int NOT NULL,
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_branch`
--

LOCK TABLES `facility_branch` WRITE;
/*!40000 ALTER TABLE `facility_branch` DISABLE KEYS */;
INSERT INTO `facility_branch` VALUES (1000,2000,'Clinic','Dummy Branch',NULL,'123 MG Road','Near Metro','Bengaluru','Karnataka','560001','India','+91-9876543210','https://example.com/branch','branch@example.com',1,'2025-11-01 17:17:12',NULL,NULL,NULL,'2025-11-01 22:47:12',NULL,'2025-11-01 22:47:12'),(1001,2001,'Clinic','Main Branch',NULL,'123 MG Road','Near Metro','Bengaluru','Karnataka','560001','India','+91-9876543210','https://example.com/branch','branch@example.com',1,'2025-11-01 17:17:12',NULL,NULL,NULL,'2025-11-01 22:47:12',NULL,'2025-11-01 22:47:12');
/*!40000 ALTER TABLE `facility_branch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facility_holiday`
--

DROP TABLE IF EXISTS `facility_holiday`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facility_holiday` (
  `facility_holiday_id` int NOT NULL,
  `facility_id` int DEFAULT NULL,
  `branch_id` int DEFAULT NULL,
  `fhol_holiday_date` date DEFAULT NULL,
  `fhol_description` text,
  `fhol_recurrence_type` tinytext,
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
  `fstf_email` varchar(20) DEFAULT NULL,
  `fstf_mobile_no` varchar(15) DEFAULT NULL,
  `fstf_gender` enum('Male','Female') DEFAULT NULL,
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
INSERT INTO `facility_staff` VALUES (1001,2001,1,'Raghavendra','K J','admin','admin@gmail.com','6363703772','Male','$2a$10$3KYx.1ca8hvj6djou7muI.y15aGpFTHl69fJ/UlkIaJmQWBXjFBB6',NULL,1,4001,NULL,NULL,NULL,NULL,1,NULL,1,'2025-11-01 17:17:12',NULL,NULL,1,'2025-11-01 22:47:12',1,'2025-11-11 14:23:33'),(1001,2001,2,'Satya','R','Satya R','satya@gmail.com','4485758474','Male','$2a$10$3KYx.1ca8hvj6djou7muI.y15aGpFTHl69fJ/UlkIaJmQWBXjFBB6','data/staff-profile-pictures/c6df954ebef948899017511157d9afc7.jpg',1,4005,NULL,NULL,NULL,NULL,0,NULL,1,NULL,NULL,NULL,1,'2025-11-27 17:11:24',1,'2025-12-03 14:51:39');
/*!40000 ALTER TABLE `facility_staff` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medical_history`
--

LOCK TABLES `medical_history` WRITE;
/*!40000 ALTER TABLE `medical_history` DISABLE KEYS */;
INSERT INTO `medical_history` VALUES (2,2001,1001202511272,'string',1,'string',1,'string',1,'string','string','string',1,'2025-11-28 12:09:59',1,'2025-11-28 12:09:59');
/*!40000 ALTER TABLE `medical_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification_channel_master`
--

DROP TABLE IF EXISTS `notification_channel_master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_channel_master` (
  `notifications_channels_master_id` int NOT NULL,
  `branch_id` int DEFAULT NULL,
  `ntcm_code` varchar(50) DEFAULT NULL,
  `ntcm__name` varchar(100) DEFAULT NULL,
  `ntcm_description` text,
  `ntcm__sms_enabled` tinyint(1) DEFAULT NULL,
  `ntcm__whatsapp_enabled` tinyint(1) DEFAULT NULL,
  `ntcm__email_enabled` tinyint(1) DEFAULT NULL,
  `ntcm__inapp_enabled` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactive_reason` varchar(200) DEFAULT NULL,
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
  `ohis_pregnancy_year` date DEFAULT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `obstetric_history`
--

LOCK TABLES `obstetric_history` WRITE;
/*!40000 ALTER TABLE `obstetric_history` DISABLE KEYS */;
INSERT INTO `obstetric_history` VALUES (2,2001,'1001202511271',1,'2025-11-28','string','string','string','Male','string','string','string',1,'2025-11-28 17:06:18',1,'2025-11-28 17:06:18'),(3,2001,'1001202511271',2,'2025-11-28','string','string','string','Female','string','string','string',1,'2025-11-28 17:07:07',1,'2025-11-28 17:07:07'),(4,2001,'1001202511272',0,'2025-11-28','string','string','string','Female','string','string','string',1,'2025-11-28 17:07:36',1,'2025-11-28 17:07:36');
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
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `obstetric_summary`
--

LOCK TABLES `obstetric_summary` WRITE;
/*!40000 ALTER TABLE `obstetric_summary` DISABLE KEYS */;
INSERT INTO `obstetric_summary` VALUES (6,2001,1001202511272,1,1,2,2,1,1,0,1,'2025-11-28 10:53:16',1,'2025-11-28 10:53:16');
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
  `pati_blood_group` smallint DEFAULT NULL,
  `pati_blood_rh_factor` smallint DEFAULT NULL,
  `pati_husband_name` varchar(40) DEFAULT NULL,
  `pati_husband_occupation` varchar(40) DEFAULT NULL,
  `pati_husband_blood_group` smallint DEFAULT NULL,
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
  `facility_id` int DEFAULT NULL,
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
INSERT INTO `patient` VALUES (1001202511271,2001,'Nandini Priya','data/patient-profile-pictures/e57327cac14b4e6094992378de13e945.jpg',NULL,'2015-01-27',10,'House wife','#52,9th main , 1st cross, 2nd left, XYZ layout, Bengaluru',NULL,563000,'Bengaluru','Karnataka','India','7777667898',NULL,'7777667898',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'0',0,NULL,1,1001,NULL,NULL,NULL,1,'2025-11-27 17:13:34',1,'2025-11-29 08:56:21'),(1001202511272,2001,'Divya',NULL,'4444','2014-02-19',11,NULL,'#52,9th main , 1st cross, 2nd left, XYZ layout, Bengaluru',NULL,563000,'Bengaluru','Karnataka','India','8892759770',NULL,'8892759770',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'0',0,NULL,1,1001,NULL,NULL,NULL,1,'2025-11-27 17:39:59',1,'2025-11-27 17:39:59');
/*!40000 ALTER TABLE `patient` ENABLE KEYS */;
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
INSERT INTO `permission` VALUES ('email_config_edit','Edit email configuration','Edit email configuration settings.',2,'email_settings','[\"email_config_view\"]',NULL,NULL,NULL,NULL),('email_config_view','View email configuration','View email configuration settings.',1,'email_settings','[]',NULL,NULL,NULL,NULL),('email_template_create','Create email templates','Create new email templates.',4,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_edit','Edit email templates','Edit existing email templates.',5,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_view','View email templates','View email templates.',3,'email_settings','[]',NULL,NULL,NULL,NULL),('facility_settings_edit','Edit facility settings','Edit facility profile and settings.',2,'facility_settings','[\"facility_settings_view\"]',NULL,NULL,NULL,NULL),('facility_settings_view','View facility details','View facility profile and core details.',1,'facility_settings','[]',NULL,NULL,NULL,NULL),('online_appointments_cancel','Cancel appointments','Cancel online appointments.',5,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_create','Create appointments','Create online appointments.',2,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_edit','Edit appointments','Edit online appointments.',3,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_reschedule','Reschedule appointments','Reschedule online appointments.',4,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_view','View appointments','View online appointments.',1,'online_appointments','[]',NULL,NULL,NULL,NULL),('patient_create','Create patients','Register new patients.',2,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_deactivate','Deactivate patients','Deactivate patient records when required.',4,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_edit','Edit patients','Edit patient information.',3,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_view','View patients','View patient profiles and details.',1,'patient_management','[]',NULL,NULL,NULL,NULL),('role_create','Create roles','Create roles.',2,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_deactivate','Deactivate roles','Deactivate roles.',4,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_edit','Edit roles','Edit existing roles.',3,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_view','View roles','View roles and their permissions.',1,'role_management','[]',NULL,NULL,NULL,NULL),('sms_config_edit','Edit SMS configuration','Edit SMS configuration settings.',2,'sms_settings','[\"sms_config_view\"]',NULL,NULL,NULL,NULL),('sms_config_view','View SMS configuration','View SMS configuration settings.',1,'sms_settings','[]',NULL,NULL,NULL,NULL),('sms_template_create','Create SMS templates','Create new SMS templates.',4,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_edit','Edit SMS templates','Edit existing SMS templates.',5,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_view','View SMS templates','View SMS templates.',3,'sms_settings','[]',NULL,NULL,NULL,NULL),('staff_create','Create staff','Create staff profiles.',2,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_deactivate','Deactivate staff','Deactivate staff profiles.',4,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_edit','Edit staff','Edit staff profiles.',3,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_view','View staff','View staff profiles.',1,'staff_management','[]',NULL,NULL,NULL,NULL),('whatsapp_config_edit','Edit WhatsApp configuration','Edit WhatsApp configuration settings.',2,'whatsapp_settings','[\"whatsapp_config_view\"]',NULL,NULL,NULL,NULL),('whatsapp_config_view','View WhatsApp configuration','View WhatsApp configuration settings.',1,'whatsapp_settings','[]',NULL,NULL,NULL,NULL),('whatsapp_template_create','Create WhatsApp templates','Create new WhatsApp templates.',4,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_edit','Edit WhatsApp templates','Edit existing WhatsApp templates.',5,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_view','View WhatsApp templates','View WhatsApp templates.',3,'whatsapp_settings','[]',NULL,NULL,NULL,NULL);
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
INSERT INTO `permission_group` VALUES ('email_settings','Email settings & templates',60,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('facility_settings','Facility settings',50,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('online_appointments','Online appointments',20,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('patient_management','Patient management',10,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('role_management','Role management',40,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('sms_settings','SMS settings & templates',70,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('staff_management','Staff management',30,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('whatsapp_settings','WhatsApp settings & templates',80,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `permission_group` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=5078 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_type_permission`
--

LOCK TABLES `role_type_permission` WRITE;
/*!40000 ALTER TABLE `role_type_permission` DISABLE KEYS */;
INSERT INTO `role_type_permission` VALUES (5001,'admin','email_config_edit',NULL,NULL,NULL,NULL),(5002,'admin','email_config_view',NULL,NULL,NULL,NULL),(5003,'admin','email_template_create',NULL,NULL,NULL,NULL),(5004,'admin','email_template_edit',NULL,NULL,NULL,NULL),(5005,'admin','email_template_view',NULL,NULL,NULL,NULL),(5006,'admin','facility_settings_edit',NULL,NULL,NULL,NULL),(5007,'admin','facility_settings_view',NULL,NULL,NULL,NULL),(5008,'admin','online_appointments_cancel',NULL,NULL,NULL,NULL),(5009,'admin','online_appointments_create',NULL,NULL,NULL,NULL),(5010,'admin','online_appointments_edit',NULL,NULL,NULL,NULL),(5011,'admin','online_appointments_reschedule',NULL,NULL,NULL,NULL),(5012,'admin','online_appointments_view',NULL,NULL,NULL,NULL),(5013,'admin','patient_create',NULL,NULL,NULL,NULL),(5014,'admin','patient_deactivate',NULL,NULL,NULL,NULL),(5015,'admin','patient_edit',NULL,NULL,NULL,NULL),(5016,'admin','patient_view',NULL,NULL,NULL,NULL),(5017,'admin','role_create',NULL,NULL,NULL,NULL),(5018,'admin','role_deactivate',NULL,NULL,NULL,NULL),(5019,'admin','role_edit',NULL,NULL,NULL,NULL),(5020,'admin','role_view',NULL,NULL,NULL,NULL),(5021,'admin','sms_config_edit',NULL,NULL,NULL,NULL),(5022,'admin','sms_config_view',NULL,NULL,NULL,NULL),(5023,'admin','sms_template_create',NULL,NULL,NULL,NULL),(5024,'admin','sms_template_edit',NULL,NULL,NULL,NULL),(5025,'admin','sms_template_view',NULL,NULL,NULL,NULL),(5026,'admin','staff_create',NULL,NULL,NULL,NULL),(5027,'admin','staff_deactivate',NULL,NULL,NULL,NULL),(5028,'admin','staff_edit',NULL,NULL,NULL,NULL),(5029,'admin','staff_view',NULL,NULL,NULL,NULL),(5030,'admin','whatsapp_config_edit',NULL,NULL,NULL,NULL),(5031,'admin','whatsapp_config_view',NULL,NULL,NULL,NULL),(5032,'admin','whatsapp_template_create',NULL,NULL,NULL,NULL),(5033,'admin','whatsapp_template_edit',NULL,NULL,NULL,NULL),(5034,'admin','whatsapp_template_view',NULL,NULL,NULL,NULL),(5035,'front_desk','email_config_edit',NULL,NULL,NULL,NULL),(5036,'front_desk','email_config_view',NULL,NULL,NULL,NULL),(5037,'front_desk','email_template_create',NULL,NULL,NULL,NULL),(5038,'front_desk','email_template_edit',NULL,NULL,NULL,NULL),(5039,'front_desk','email_template_view',NULL,NULL,NULL,NULL),(5040,'front_desk','facility_settings_edit',NULL,NULL,NULL,NULL),(5041,'front_desk','facility_settings_view',NULL,NULL,NULL,NULL),(5042,'front_desk','online_appointments_cancel',NULL,NULL,NULL,NULL),(5043,'front_desk','online_appointments_create',NULL,NULL,NULL,NULL),(5044,'front_desk','online_appointments_edit',NULL,NULL,NULL,NULL),(5045,'front_desk','online_appointments_reschedule',NULL,NULL,NULL,NULL),(5046,'front_desk','online_appointments_view',NULL,NULL,NULL,NULL),(5047,'front_desk','patient_create',NULL,NULL,NULL,NULL),(5048,'front_desk','patient_deactivate',NULL,NULL,NULL,NULL),(5049,'front_desk','patient_edit',NULL,NULL,NULL,NULL),(5050,'front_desk','patient_view',NULL,NULL,NULL,NULL),(5051,'front_desk','role_create',NULL,NULL,NULL,NULL),(5052,'front_desk','role_deactivate',NULL,NULL,NULL,NULL),(5053,'front_desk','role_edit',NULL,NULL,NULL,NULL),(5054,'front_desk','role_view',NULL,NULL,NULL,NULL),(5055,'front_desk','sms_config_edit',NULL,NULL,NULL,NULL),(5056,'front_desk','sms_config_view',NULL,NULL,NULL,NULL),(5057,'front_desk','sms_template_create',NULL,NULL,NULL,NULL),(5058,'front_desk','sms_template_edit',NULL,NULL,NULL,NULL),(5059,'front_desk','sms_template_view',NULL,NULL,NULL,NULL),(5060,'front_desk','staff_create',NULL,NULL,NULL,NULL),(5061,'front_desk','staff_deactivate',NULL,NULL,NULL,NULL),(5062,'front_desk','staff_edit',NULL,NULL,NULL,NULL),(5063,'front_desk','staff_view',NULL,NULL,NULL,NULL),(5064,'front_desk','whatsapp_config_edit',NULL,NULL,NULL,NULL),(5065,'front_desk','whatsapp_config_view',NULL,NULL,NULL,NULL),(5066,'front_desk','whatsapp_template_create',NULL,NULL,NULL,NULL),(5067,'front_desk','whatsapp_template_edit',NULL,NULL,NULL,NULL),(5068,'front_desk','whatsapp_template_view',NULL,NULL,NULL,NULL),(5069,'doctor','online_appointments_cancel',NULL,NULL,NULL,NULL),(5070,'doctor','online_appointments_create',NULL,NULL,NULL,NULL),(5071,'doctor','online_appointments_edit',NULL,NULL,NULL,NULL),(5072,'doctor','online_appointments_reschedule',NULL,NULL,NULL,NULL),(5073,'doctor','online_appointments_view',NULL,NULL,NULL,NULL),(5074,'doctor','patient_create',NULL,NULL,NULL,NULL),(5075,'doctor','patient_deactivate',NULL,NULL,NULL,NULL),(5076,'doctor','patient_edit',NULL,NULL,NULL,NULL),(5077,'doctor','patient_view',NULL,NULL,NULL,NULL);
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
-- Table structure for table `staff_login_session`
--

DROP TABLE IF EXISTS `staff_login_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_login_session` (
  `session_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_staff_id` int NOT NULL,
  `identifier_used` varchar(150) DEFAULT NULL,
  `email` varchar(60) DEFAULT NULL,
  `username` varchar(150) DEFAULT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `secret_key` varchar(32) NOT NULL,
  `login_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) DEFAULT NULL,
  `logout_at` datetime(6) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `uk_staff_login_session_secret_key` (`secret_key`),
  KEY `idx_staff_login_session_staff_id` (`facility_staff_id`),
  KEY `idx_staff_login_session_active` (`is_active`),
  CONSTRAINT `fk_staff_login_session_staff` FOREIGN KEY (`facility_staff_id`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB AUTO_INCREMENT=110 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_login_session`
--

LOCK TABLES `staff_login_session` WRITE;
/*!40000 ALTER TABLE `staff_login_session` DISABLE KEYS */;
INSERT INTO `staff_login_session` VALUES (71,2,'satya@gmail.com','satya@gmail.com','Satya R','4485758474','4dca02a3d15746f4aa10cf407b05e0af','2025-11-27 22:38:49.537246','2025-11-28 10:38:49.537246',NULL,NULL,NULL,1),(72,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','92b5a991b27841939a17a1315fb43d3b','2025-11-28 10:32:45.593730','2025-11-28 22:32:45.593730','2025-11-28 10:41:48.150487',NULL,NULL,0),(73,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','b0e8533afb734496ac306ee516c4c5ab','2025-11-28 10:41:48.159510','2025-11-28 22:41:48.159510','2025-11-28 10:42:20.475850',NULL,NULL,0),(74,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','1c990eebd2894a188cf059a4f7d0c6ca','2025-11-28 10:42:20.482871','2025-11-28 22:42:20.482871','2025-11-28 10:43:13.438434',NULL,NULL,0),(75,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','43637579699b4b759c307ee1bb4390a1','2025-11-28 10:43:13.443052','2025-11-28 22:43:13.443052','2025-11-28 10:44:16.271117',NULL,NULL,0),(76,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','7d82394547584ffc8a4e1ef197ff5e28','2025-11-28 10:44:16.276146','2025-11-28 22:44:16.276146','2025-11-28 10:44:56.541748',NULL,NULL,0),(77,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','924aab7c8d5f4af29aa6cfa7611f98e3','2025-11-28 10:44:56.546613','2025-11-28 22:44:56.546613','2025-11-28 15:15:22.537509',NULL,NULL,0),(78,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','8803ccb50f224b10bd234484e3399b75','2025-11-28 15:15:22.577345','2025-11-29 03:15:22.577345','2025-11-28 15:25:52.838824',NULL,NULL,0),(79,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','b623ef7329d543f0a9cedccd23137b94','2025-11-28 15:25:52.847471','2025-11-29 03:25:52.847471','2025-11-28 19:48:38.879387',NULL,NULL,0),(80,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','3e3b1d207c2f41e2baa7f833160dddf2','2025-11-28 19:48:38.988897','2025-11-29 07:48:38.988897','2025-11-28 19:55:38.410996',NULL,NULL,0),(81,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','f7075fc72d624055a6958037a591589e','2025-11-28 19:55:38.421503','2025-11-29 07:55:38.421503','2025-11-29 08:09:53.323121',NULL,NULL,0),(82,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','51c5de3fd2584af1856b2f8683c06a05','2025-11-29 08:09:53.330700','2025-11-29 20:09:53.330700','2025-11-29 12:48:13.685913',NULL,NULL,0),(83,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','3ef02c40dbad428d8eeda964aaecf2ef','2025-11-29 12:48:13.690756','2025-11-30 00:48:13.690756','2025-11-29 12:50:10.806807',NULL,NULL,0),(84,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','19b6c51994134fbb8d863918da10dfa0','2025-11-29 12:50:10.810569','2025-11-30 00:50:10.810569','2025-11-29 15:32:03.125481',NULL,NULL,0),(85,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','13b2d491550143ab94e4e88b0334fe0a','2025-11-29 15:32:03.130505','2025-11-30 03:32:03.130505','2025-11-29 15:32:19.417219',NULL,NULL,0),(86,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','94bfc65605224962be94073b043b4660','2025-11-29 15:32:19.421787','2025-11-30 03:32:19.421787','2025-11-29 16:39:53.276831',NULL,NULL,0),(87,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','b0117ec3663f4b4f9a35d84aea236d36','2025-11-29 16:39:53.283589','2025-11-30 04:39:53.283589','2025-11-29 23:29:06.781240',NULL,NULL,0),(88,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','16499aea22b0444ab22139096d4b9b48','2025-11-29 23:29:06.786267','2025-11-30 11:29:06.786267','2025-11-30 11:07:00.954626',NULL,NULL,0),(89,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','1a5675f37a6048b4917ab1c710cf0d87','2025-11-30 11:07:00.958523','2025-11-30 23:07:00.958523','2025-11-30 13:37:21.890387',NULL,NULL,0),(90,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','1b54ef6e2af64405a7510e4b6dbba5ab','2025-11-30 13:37:21.897089','2025-12-01 01:37:21.897089','2025-11-30 13:37:52.363268',NULL,NULL,0),(91,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','859f0b985c1040af982a5de8bef6a03c','2025-11-30 13:37:52.367161','2025-12-01 01:37:52.367161','2025-11-30 15:11:16.742332',NULL,NULL,0),(92,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','fe928cce0664421d87173eb4473f9a87','2025-11-30 15:11:16.746141','2025-12-01 03:11:16.746141','2025-11-30 19:33:38.522101',NULL,NULL,0),(93,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','c6f9c2cb7ea3483380a47c314ab75d90','2025-11-30 19:33:38.526029','2025-12-01 07:33:38.526029','2025-12-01 08:47:44.355446',NULL,NULL,0),(94,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','fd0fe046715e4a69a8999bf58d9a1020','2025-12-01 08:47:44.360378','2025-12-01 20:47:44.360378','2025-12-01 09:14:02.841553',NULL,NULL,0),(95,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','644245434b144c9a929cece8b9d8bf88','2025-12-01 09:14:02.846531','2025-12-01 21:14:02.846531','2025-12-01 09:14:12.314827',NULL,NULL,0),(96,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','dafe94e4551f4b6284cf9d17c3f670ca','2025-12-01 09:14:12.319340','2025-12-01 21:14:12.319340','2025-12-01 09:14:17.707833',NULL,NULL,0),(97,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','31b2cf2fa0404690926a138ee3528c4b','2025-12-01 09:14:17.710628','2025-12-01 21:14:17.710628','2025-12-01 11:23:06.615602',NULL,NULL,0),(98,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','fd730c81bf2b4b2bb57ce5f300469c0d','2025-12-01 11:23:06.620465','2025-12-01 23:23:06.620465','2025-12-01 11:44:03.447899',NULL,NULL,0),(99,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','dcde0ec6d8ac4a87856181dccb3963e7','2025-12-01 11:44:03.452974','2025-12-01 23:44:03.452974','2025-12-01 18:42:14.427461',NULL,NULL,0),(100,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','251f8e3ae25644d5a9b5b05c1fdf2a87','2025-12-01 18:42:14.431278','2025-12-02 06:42:14.431278','2025-12-01 21:04:43.784954',NULL,NULL,0),(101,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','2e6e1429605d427f9fd2dac13ac186cd','2025-12-01 21:04:43.969500','2025-12-02 09:04:43.969500','2025-12-01 21:51:45.270226',NULL,NULL,0),(102,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','626e7af474bb4d92b655e643b892152c','2025-12-01 21:51:45.407850','2025-12-02 09:51:45.407850','2025-12-02 11:20:31.206341',NULL,NULL,0),(103,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','c6197409355540a89c5bb2514e780d17','2025-12-02 11:20:31.629345','2025-12-02 23:20:31.629345','2025-12-02 14:15:15.511723',NULL,NULL,0),(104,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','bc6afb724b934aa6801d5fb2df4c033a','2025-12-02 14:15:15.544293','2025-12-03 02:15:15.544293','2025-12-02 14:17:09.052634',NULL,NULL,0),(105,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','82bb7674f48a48da9f38f4e3767460dc','2025-12-02 14:17:09.055928','2025-12-03 02:17:09.055928','2025-12-02 14:20:49.240719',NULL,NULL,0),(106,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','9a3edd1ae15146cca31ece390fc982a4','2025-12-02 14:20:49.251089','2025-12-03 02:20:49.251089','2025-12-03 01:48:39.145971',NULL,NULL,0),(107,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','3de3c813331948d282dcfcb6efb18881','2025-12-03 01:48:39.333240','2025-12-03 13:48:39.333240','2025-12-03 21:59:34.085862',NULL,NULL,0),(108,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','9f46ecbd1f804345b7ea94d6cd870a3c','2025-12-03 21:59:34.632940','2025-12-04 09:59:34.632940','2025-12-05 09:34:42.673249',NULL,NULL,0),(109,1,'admin@gmail.com','admin@gmail.com','admin','6363703772','62776e4f464440c4bdca4b8361326d5e','2025-12-05 09:34:43.629754','2025-12-05 21:34:43.629754',NULL,NULL,NULL,1);
/*!40000 ALTER TABLE `staff_login_session` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=4008 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_role`
--

LOCK TABLES `staff_role` WRITE;
/*!40000 ALTER TABLE `staff_role` DISABLE KEYS */;
INSERT INTO `staff_role` VALUES (1001,2001,4001,'Super Admin',NULL,'admin',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,2001,4002,'Manager',NULL,'admin',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,2001,4003,'Supervisor',NULL,'admin',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,2001,4004,'Front Desk',NULL,'front_desk',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,2001,4005,'Doctor',NULL,'doctor',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,2001,4006,'Front Desk',NULL,'front_desk',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(1001,NULL,4007,'Specialist b','Specialist doctor nnn','doctor','0',1,NULL,NULL,NULL,1,'2025-11-27 17:09:10',1,'2025-11-27 17:09:57');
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
) ENGINE=InnoDB AUTO_INCREMENT=6133 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_role_permission`
--

LOCK TABLES `staff_role_permission` WRITE;
/*!40000 ALTER TABLE `staff_role_permission` DISABLE KEYS */;
INSERT INTO `staff_role_permission` VALUES (6001,4001,'email_config_edit',NULL),(6002,4001,'email_config_view',NULL),(6003,4001,'email_template_create',NULL),(6004,4001,'email_template_edit',NULL),(6005,4001,'email_template_view',NULL),(6006,4001,'facility_settings_edit',NULL),(6007,4001,'facility_settings_view',NULL),(6008,4001,'online_appointments_cancel',NULL),(6009,4001,'online_appointments_create',NULL),(6010,4001,'online_appointments_edit',NULL),(6011,4001,'online_appointments_reschedule',NULL),(6012,4001,'online_appointments_view',NULL),(6013,4001,'patient_create',NULL),(6014,4001,'patient_deactivate',NULL),(6015,4001,'patient_edit',NULL),(6016,4001,'patient_view',NULL),(6017,4001,'role_create',NULL),(6018,4001,'role_deactivate',NULL),(6019,4001,'role_edit',NULL),(6020,4001,'role_view',NULL),(6021,4001,'sms_config_edit',NULL),(6022,4001,'sms_config_view',NULL),(6023,4001,'sms_template_create',NULL),(6024,4001,'sms_template_edit',NULL),(6025,4001,'sms_template_view',NULL),(6026,4001,'staff_create',NULL),(6027,4001,'staff_deactivate',NULL),(6028,4001,'staff_edit',NULL),(6029,4001,'staff_view',NULL),(6030,4001,'whatsapp_config_edit',NULL),(6031,4001,'whatsapp_config_view',NULL),(6032,4001,'whatsapp_template_create',NULL),(6033,4001,'whatsapp_template_edit',NULL),(6034,4001,'whatsapp_template_view',NULL),(6035,4002,'online_appointments_cancel',NULL),(6036,4002,'online_appointments_edit',NULL),(6037,4002,'online_appointments_reschedule',NULL),(6038,4002,'online_appointments_view',NULL),(6039,4002,'patient_deactivate',NULL),(6040,4002,'patient_edit',NULL),(6041,4002,'patient_view',NULL),(6042,4003,'online_appointments_cancel',NULL),(6043,4003,'online_appointments_create',NULL),(6044,4003,'online_appointments_edit',NULL),(6045,4003,'online_appointments_reschedule',NULL),(6046,4003,'online_appointments_view',NULL),(6047,4003,'patient_create',NULL),(6048,4003,'patient_deactivate',NULL),(6049,4003,'patient_edit',NULL),(6050,4003,'patient_view',NULL),(6051,4003,'staff_create',NULL),(6052,4003,'staff_deactivate',NULL),(6053,4003,'staff_edit',NULL),(6054,4003,'staff_view',NULL),(6055,4004,'email_config_edit',NULL),(6056,4004,'email_config_view',NULL),(6057,4004,'email_template_create',NULL),(6058,4004,'email_template_edit',NULL),(6059,4004,'email_template_view',NULL),(6060,4004,'facility_settings_edit',NULL),(6061,4004,'facility_settings_view',NULL),(6062,4004,'online_appointments_cancel',NULL),(6063,4004,'online_appointments_create',NULL),(6064,4004,'online_appointments_edit',NULL),(6065,4004,'online_appointments_reschedule',NULL),(6066,4004,'online_appointments_view',NULL),(6067,4004,'patient_create',NULL),(6068,4004,'patient_deactivate',NULL),(6069,4004,'patient_edit',NULL),(6070,4004,'patient_view',NULL),(6071,4004,'role_create',NULL),(6072,4004,'role_deactivate',NULL),(6073,4004,'role_edit',NULL),(6074,4004,'role_view',NULL),(6075,4004,'sms_config_edit',NULL),(6076,4004,'sms_config_view',NULL),(6077,4004,'sms_template_create',NULL),(6078,4004,'sms_template_edit',NULL),(6079,4004,'sms_template_view',NULL),(6080,4004,'staff_create',NULL),(6081,4004,'staff_deactivate',NULL),(6082,4004,'staff_edit',NULL),(6083,4004,'staff_view',NULL),(6084,4004,'whatsapp_config_edit',NULL),(6085,4004,'whatsapp_config_view',NULL),(6086,4004,'whatsapp_template_create',NULL),(6087,4004,'whatsapp_template_edit',NULL),(6088,4004,'whatsapp_template_view',NULL),(6089,4005,'email_config_edit',NULL),(6090,4005,'email_config_view',NULL),(6091,4005,'email_template_create',NULL),(6092,4005,'email_template_edit',NULL),(6093,4005,'email_template_view',NULL),(6094,4005,'facility_settings_edit',NULL),(6095,4005,'facility_settings_view',NULL),(6096,4005,'online_appointments_cancel',NULL),(6097,4005,'online_appointments_create',NULL),(6098,4005,'online_appointments_edit',NULL),(6099,4005,'online_appointments_reschedule',NULL),(6100,4005,'online_appointments_view',NULL),(6101,4005,'patient_create',NULL),(6102,4005,'patient_deactivate',NULL),(6103,4005,'patient_edit',NULL),(6104,4005,'patient_view',NULL),(6105,4005,'role_create',NULL),(6106,4005,'role_deactivate',NULL),(6107,4005,'role_edit',NULL),(6108,4005,'role_view',NULL),(6109,4005,'sms_config_edit',NULL),(6110,4005,'sms_config_view',NULL),(6111,4005,'sms_template_create',NULL),(6112,4005,'sms_template_edit',NULL),(6113,4005,'sms_template_view',NULL),(6114,4005,'staff_create',NULL),(6115,4005,'staff_deactivate',NULL),(6116,4005,'staff_edit',NULL),(6117,4005,'staff_view',NULL),(6118,4005,'whatsapp_config_edit',NULL),(6119,4005,'whatsapp_config_view',NULL),(6120,4005,'whatsapp_template_create',NULL),(6121,4005,'whatsapp_template_edit',NULL),(6122,4005,'whatsapp_template_view',NULL),(6123,4006,'whatsapp_template_view',NULL),(6124,4007,'patient_deactivate',NULL),(6125,4007,'online_appointments_view',NULL),(6126,4007,'online_appointments_reschedule',NULL),(6127,4007,'online_appointments_create',NULL),(6128,4007,'online_appointments_edit',NULL),(6129,4007,'patient_edit',NULL),(6130,4007,'patient_view',NULL),(6131,4007,'patient_create',NULL),(6132,4007,'online_appointments_cancel',NULL);
/*!40000 ALTER TABLE `staff_role_permission` ENABLE KEYS */;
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

-- Dump completed on 2025-12-05 11:10:33


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_availability`
CHANGE COLUMN `davl_break_slots` `davl_break_slots` JSON NULL DEFAULT NULL ;


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_availability`
CHANGE COLUMN `inactive_reason` `inactivated_reason` VARCHAR(200) NULL DEFAULT NULL ;


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
ADD COLUMN `is_active` TINYINT(1) NULL AFTER `version`,
ADD COLUMN `activated_at` TIMESTAMP NULL AFTER `is_active`,
ADD COLUMN `inactivated_at` TIMESTAMP NULL AFTER `activated_at`,
ADD COLUMN `inactivated_reason` VARCHAR(200) NULL AFTER `inactivated_at`;


ALTER TABLE `aryamba_clinical_management_dev`.`appointment`
CHANGE COLUMN `inactive_reason` `inactivated_reason` VARCHAR(200) NULL DEFAULT NULL ;


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
DROP FOREIGN KEY `fk_doctor_timeslots_doctor_availability`;
ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
CHANGE COLUMN `doctor_availability_Id` `doctor_availability_id` INT NULL DEFAULT NULL ;
ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
ADD CONSTRAINT `fk_doctor_timeslots_doctor_availability`
  FOREIGN KEY (`doctor_availability_id`)
  REFERENCES `aryamba_clinical_management_dev`.`doctor_availability` (`doctor_availability_id`);


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_nonworking_days`
CHANGE COLUMN `dnwd_from_datetime` `dnwd_from_datetime` TIME NULL DEFAULT NULL ,
CHANGE COLUMN `dnwd_to_datetime` `dnwd_to_datetime` TIME NULL DEFAULT NULL ,
CHANGE COLUMN `dnwd_description` `dnwd_description` TEXT NULL DEFAULT NULL ;

ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
CHANGE COLUMN `dtsl_is_booked` `dtsl_is_booked` TINYINT NULL DEFAULT NULL ;


ALTER TABLE `aryamba_clinical_management_dev`.`doctor_timeslots`
CHANGE COLUMN `dtsl_booking_date` `dtsl_booking_date` DATE NULL DEFAULT NULL ;
