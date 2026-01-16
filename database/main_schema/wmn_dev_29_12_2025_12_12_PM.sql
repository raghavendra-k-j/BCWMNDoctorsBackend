-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: wmn_dev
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
-- Table structure for table `account_setup`
--

DROP TABLE IF EXISTS `account_setup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account_setup` (
  `account_setup_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `parent_setup_id` bigint DEFAULT NULL,
  `token` varchar(255) DEFAULT NULL,
  `expires_at` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`account_setup_id`),
  KEY `idx_account_setup_token` (`token`),
  KEY `idx_staff` (`staff_id`),
  KEY `idx_patient` (`patient_id`),
  CONSTRAINT `chk_token_owner` CHECK ((((`staff_id` is not null) and (`patient_id` is null)) or ((`staff_id` is null) and (`patient_id` is not null))))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account_setup`
--

LOCK TABLES `account_setup` WRITE;
/*!40000 ALTER TABLE `account_setup` DISABLE KEYS */;
INSERT INTO `account_setup` VALUES (1,NULL,NULL,1202512201,NULL,'b1ac41c4f15641018208837a32d53d5b','2025-12-23 11:32:45',NULL,'2025-12-20 11:32:45',NULL,NULL),(2,1,NULL,1202512202,NULL,'ea2991a61544492cb92b56feab54b543','2025-12-21 18:48:13',NULL,'2025-12-20 18:48:13',NULL,'2025-12-21 02:41:06'),(3,1,NULL,1202512281,NULL,'ecb30c638b57462c896788ec6ff64ab0','2025-12-29 12:12:11',2,'2025-12-28 12:12:11',NULL,'2025-12-28 12:12:11');
/*!40000 ALTER TABLE `account_setup` ENABLE KEYS */;
UNLOCK TABLES;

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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment`
--

LOCK TABLES `appointment` WRITE;
/*!40000 ALTER TABLE `appointment` DISABLE KEYS */;
INSERT INTO `appointment` VALUES (1,1,NULL,1202512161,2,1,'APPT-20251216192805','2025-12-16','2025-12-16 20:00:00','2025-12-16 20:30:00','CANCELLED',NULL,500.00,0,1,'ONLINE',1,1,'Some reason',NULL,NULL,NULL,'2025-12-16 19:38:59','testing reason',NULL,1,'2025-12-16 19:28:06',1,'2025-12-16 19:38:59',1,3),(2,1,NULL,1202512161,2,2,'APPT-20251217091508','2025-12-17','2025-12-17 09:30:00','2025-12-17 10:00:00','CONFIRMED',NULL,500.00,0,2,'ONLINE',1,1,'some reason',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2025-12-17 09:15:08',1,'2025-12-17 09:15:55',1,2),(3,1,NULL,1202512161,2,4,'APPT-20251229115613','2025-12-29','2025-12-29 13:00:00','2025-12-29 13:30:00','CONFIRMED',NULL,500.00,0,3,'ONLINE',1,1,'sdada','sdadad',NULL,NULL,NULL,NULL,NULL,NULL,'2025-12-29 11:56:13',1,'2025-12-29 11:56:51',1,2);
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_meeting`
--

LOCK TABLES `appointment_meeting` WRITE;
/*!40000 ALTER TABLE `appointment_meeting` DISABLE KEYS */;
INSERT INTO `appointment_meeting` VALUES (1,1,'a56ed43154e44ba5b671a1823edfa17e','89d006d434b44b79bb282237428ad5ef','1e426211e26d411682c1789e5e4e6ff4','7070e95581f74848b15f397f43d8a236','2025-12-16 19:34:44','2025-12-16 19:34:44'),(2,2,'ac40499304764a79b702917504331bcc','8d560078eb154824b1b3aa730b0cd62f','f22feb78f5d84e66aaa1ba6f979d9f42','1dfedab555074f8c928fdec4d6489d93','2025-12-17 09:15:55','2025-12-17 09:15:55'),(3,3,'c8aea43410e04b83b030386c9a32d366','b5469f624ab240b3841180ca4a497e59','887da37dcdd04a13882eca8f32a35bea','2812f666445e4811acf0ff7728364d6b','2025-12-29 11:56:51','2025-12-29 11:56:51');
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointment_payment`
--

LOCK TABLES `appointment_payment` WRITE;
/*!40000 ALTER TABLE `appointment_payment` DISABLE KEYS */;
INSERT INTO `appointment_payment` VALUES (1,1,'6f990197fa7c4acbb4085ae575c007b9','SUCCESS',500.00,'order_RsJ8MhzwnxLvXL','2025-12-16 19:28:06',1,'2025-12-16 19:34:45',2),(2,2,'6dbd5b4676e9404c8fd03a3770b39187','SUCCESS',500.00,'order_RsXDyNfpDyUyCN','2025-12-17 09:15:08',1,'2025-12-17 09:15:55',2),(3,3,'c10003307a734886b1f6af4b4c450774','SUCCESS',500.00,'order_RxKNZLyvLfrBdh','2025-12-29 11:56:13',1,'2025-12-29 11:56:51',2);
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
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (1,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(2,'facility',NULL,'fcty_address_line1','1','ADDRESS LINE 1','XYZ Place','1',NULL,NULL,NULL,NULL),(3,'facility',NULL,'fcty_address_landmark','1','LANDMARK','XYZ Landmark','1',NULL,NULL,NULL,NULL),(4,'facility',NULL,'fcty_city','1','CITY NAME','Banglore','1',NULL,NULL,NULL,NULL),(5,'facility',NULL,'fcty_state','1','STATE NAME','Karnata','1',NULL,NULL,NULL,NULL),(6,'facility',NULL,'fcty_pincode','1','000000','571101','1',NULL,NULL,NULL,NULL),(7,'facility',NULL,'fcty_country','1','COUNTRY NAME','India','1',NULL,NULL,NULL,NULL),(8,'facility',NULL,'fcty_contact_number','1','PHONE NUMBER','9876543210','1',NULL,NULL,NULL,NULL),(9,'facility',NULL,'fcty_email','1','EMAIL ADDRESS','16102000.raghu@gmail.com','1',NULL,NULL,NULL,NULL),(10,'facility',NULL,'fcty_website','1','WEBSITE URL',NULL,'1',NULL,NULL,NULL,NULL),(11,'facility',NULL,'fcty_teleconsultation_phone','1','PHONE NUMBER','6363703772','1',NULL,NULL,NULL,NULL),(12,'facility',NULL,'updated_by','1',NULL,'1','1',NULL,NULL,NULL,NULL),(13,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(14,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(15,'facility',NULL,'fcty_logo','1',NULL,'data/facility-logos/bd0754da10954108938323babc199d9a.png','1',NULL,NULL,NULL,NULL),(16,'facility',NULL,'updated_at','1','2025-12-16T22:01:28','2025-12-17T08:41:12.553294300','1',NULL,NULL,NULL,NULL),(17,'facility',NULL,'fcty_logo','1','data/facility-logos/bd0754da10954108938323babc199d9a.png',NULL,'1',NULL,NULL,NULL,NULL),(18,'facility',NULL,'updated_at','1','2025-12-17T08:41:13','2025-12-17T08:41:21.454789200','1',NULL,NULL,NULL,NULL),(19,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(20,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(21,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(22,'facility',NULL,'fcty_logo','1',NULL,'data/facility-logos/484a91ca5a1345febd1791d66854e318.png','1',NULL,NULL,NULL,NULL),(23,'facility',NULL,'updated_at','1','2025-12-17T09:04:49','2025-12-17T09:08:32.612472','1',NULL,NULL,NULL,NULL),(24,'patient',NULL,'pati_profile_picture_url','1202512161',NULL,'data/patient-profile-pictures/733f81fafeb84254b958ece59f111b16.png','1',NULL,NULL,NULL,NULL),(25,'patient',NULL,'updated_at','1202512161','2025-12-16T19:25:43','2025-12-17T09:12:45.560872700','1',NULL,NULL,NULL,NULL),(26,'patient',NULL,'pati_email','1202512161','16102000.raghu@gmail.com','16102000.raghu2@gmail.com','1',NULL,NULL,NULL,NULL),(27,'patient',NULL,'pati_phone_primary','1202512161','9876543210','6363703772','2',NULL,NULL,NULL,NULL),(28,'patient',NULL,'updated_by','1202512161','1','2','2',NULL,NULL,NULL,NULL),(29,'doctor_details',NULL,'ddet_speciality','2','General Physician','sdfsdf','2',NULL,NULL,NULL,NULL),(30,'doctor_details',NULL,'ddet_qualification','2','MBBS','sd','2',NULL,NULL,NULL,NULL),(31,'doctor_details',NULL,'ddet_medical_registration_no','2','9876543210','dffsdf','2',NULL,NULL,NULL,NULL),(32,'doctor_details',NULL,'ddet_career_start_date','2','2025-12-15','2025-12-01','2',NULL,NULL,NULL,NULL),(33,'doctor_details',NULL,'updated_by','2','1','2','2',NULL,NULL,NULL,NULL),(34,'doctor_details',NULL,'ddet_speciality','2','sdfsdf','General Physician','2',NULL,NULL,NULL,NULL),(35,'doctor_details',NULL,'ddet_qualification','2','sd','MMBS','2',NULL,NULL,NULL,NULL),(36,'doctor_details',NULL,'ddet_medical_registration_no','2','dffsdf','123456','2',NULL,NULL,NULL,NULL),(37,'doctor_details',NULL,'ddet_career_start_date','2','2025-12-01','2025-11-30','2',NULL,NULL,NULL,NULL);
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `config`
--

LOCK TABLES `config` WRITE;
/*!40000 ALTER TABLE `config` DISABLE KEYS */;
INSERT INTO `config` VALUES (1,1,'appointments.booking-min-advance-minutes','{\"value\":10}','NUMBER','appointments','2025-12-17 09:14:30');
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
  `ddet_qualification` varchar(255) DEFAULT NULL,
  `ddet_medical_registration_no` varchar(255) DEFAULT NULL,
  `ddet_medical_certificate_url` varchar(255) DEFAULT NULL,
  `ddet_career_start_date` date DEFAULT NULL,
  `ddet_facility_join_date` date DEFAULT NULL,
  `ddet_overall_years_of_experience` int DEFAULT NULL,
  `ddet_digital_signature_url` varchar(255) DEFAULT NULL,
  `ddet_doctor_profile_completed` tinyint DEFAULT NULL,
  `online_consultation_fee` varchar(100) DEFAULT NULL,
  `offline_consultation_fee` varchar(100) DEFAULT NULL,
  `ddet_facebook_link` varchar(100) DEFAULT NULL,
  `ddet_linkedin_link` varchar(100) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  KEY `doctor_details_facility` (`facility_id`),
  KEY `doctor_details_facility_branch` (`branch_id`),
  KEY `doctor_details_facility_staff` (`doctor_id`),
  KEY `doctor_details_facility_staff_createdby` (`created_by`),
  KEY `doctor_details_facility_staff_updatedby` (`updated_by`),
  CONSTRAINT `doctor_details_facility` FOREIGN KEY (`facility_id`) REFERENCES `facility` (`facility_id`),
  CONSTRAINT `doctor_details_facility_branch` FOREIGN KEY (`branch_id`) REFERENCES `facility_branch` (`branch_id`),
  CONSTRAINT `doctor_details_facility_staff` FOREIGN KEY (`doctor_id`) REFERENCES `facility_staff` (`facility_staff_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_details`
--

LOCK TABLES `doctor_details` WRITE;
/*!40000 ALTER TABLE `doctor_details` DISABLE KEYS */;
INSERT INTO `doctor_details` VALUES (NULL,NULL,2,'General Physician','MMBS','123456','data/staff-reg-certificates/3987ee17c08f439288c86ce6f5413e4d.pdf','2025-11-30','2025-12-16',0,'data/staff-digital-signatures/c35766fa15634870852cfe4e872bffb0.jpg',NULL,NULL,NULL,NULL,NULL,1,'2025-12-16 19:24:19',2,'2025-12-29 09:05:25');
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor_timeslots`
--

LOCK TABLES `doctor_timeslots` WRITE;
/*!40000 ALTER TABLE `doctor_timeslots` DISABLE KEYS */;
INSERT INTO `doctor_timeslots` VALUES (1,1,1,NULL,2,'2025-12-16','2025-12-16 20:00:00','2025-12-16 20:30:00',0,NULL,NULL,'Available',NULL,NULL,NULL,NULL,NULL,1,'2025-12-16 19:24:33',1,'2025-12-16 19:38:59',3),(2,1,1,NULL,2,'2025-12-17','2025-12-17 09:30:00','2025-12-17 10:00:00',0,NULL,NULL,'Booked',2,NULL,NULL,NULL,NULL,1,'2025-12-17 09:13:25',1,'2025-12-17 09:15:55',2),(3,1,1,NULL,2,'2025-12-29','2025-12-29 00:00:00','2025-12-29 01:00:00',0,NULL,NULL,'Available',NULL,NULL,1,NULL,NULL,1,'2025-12-29 11:55:20',1,'2025-12-29 11:55:20',0),(4,1,1,NULL,2,'2025-12-29','2025-12-29 13:00:00','2025-12-29 13:30:00',0,NULL,NULL,'Booked',3,NULL,1,NULL,NULL,1,'2025-12-29 11:55:55',1,'2025-12-29 11:56:51',2);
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
INSERT INTO `facility` VALUES (1,'WMN Healthcare','Hospital','data/facility-logos/484a91ca5a1345febd1791d66854e318.png','XYZ Place','XYZ Landmark','Banglore','Karnata','571101','India','9876543210',NULL,'16102000.raghu@gmail.com','FAC-000001',NULL,NULL,NULL,NULL,'6363703772',1,'2025-12-16 13:53:05',NULL,NULL,NULL,'2025-12-16 19:23:05',1,'2025-12-17 09:08:33');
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
  `facility_staff_id` int NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` bigint DEFAULT NULL,
  `fstf_first_name` varchar(50) DEFAULT NULL,
  `fstf_last_name` varchar(50) DEFAULT NULL,
  `fstf_user_name` varchar(40) DEFAULT NULL,
  `fstf_email` varchar(60) DEFAULT NULL,
  `fstf_mobile_no` varchar(15) DEFAULT NULL,
  `fstf_gender` enum('MALE','FEMALE') DEFAULT NULL,
  `fstf_password` varchar(255) DEFAULT NULL,
  `fstf_init_password_changed` tinyint(1) DEFAULT NULL,
  `fstf_profile_picture_url` varchar(255) DEFAULT NULL,
  `fstf_show_profile_picture` tinyint(1) DEFAULT NULL,
  `staff_role_id` int DEFAULT NULL,
  `fstf_is_email_verified` tinyint(1) DEFAULT NULL,
  `fstf_email_verified_at` datetime DEFAULT NULL,
  `fstf_is_mobile_verified` tinyint(1) DEFAULT NULL,
  `fstf_mobile_verified_at` datetime DEFAULT NULL,
  `tac_accepted` tinyint(1) DEFAULT NULL,
  `tac_accepted_at` datetime DEFAULT NULL,
  `consent_accepted_version` int DEFAULT NULL,
  `consent_accepted_at` datetime DEFAULT NULL,
  `account_setup_completed` tinyint DEFAULT NULL,
  `onboarding_completed` tinyint DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`facility_staff_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_staff`
--

LOCK TABLES `facility_staff` WRITE;
/*!40000 ALTER TABLE `facility_staff` DISABLE KEYS */;
INSERT INTO `facility_staff` VALUES (1,1,1,'System','Administrator','admin','admin@gmail.com','PHONE NUMBER','MALE','$2a$10$7IP6TG4TPKfzP.pMZNUEceNpCIV7B3/LihS3HRKFB3VDTA4oGcleC',1,NULL,0,1,NULL,NULL,NULL,NULL,0,NULL,0,'2025-12-29 09:15:07',1,0,1,NULL,NULL,NULL,'2025-12-16 19:23:05',NULL,'2025-12-29 09:15:40'),(2,1,1,'Dr Raghavendra','K J','dr_raghavendra_kj','16102000.raghu2@gmail.com','9876543210','MALE','$2a$10$rey/3JhQdESOIhczjdict.ZvMZufG9qlfBaYBFnNLyzEH6f0ommKa',1,'data/staff-profile-pictures/a7b765f7cc17415b840ce622af3134a7.png',1,2,1,'2025-12-26 11:15:01',0,'2025-12-26 10:35:17',0,NULL,1,'2025-12-29 02:56:39',0,1,1,NULL,NULL,1,'2025-12-16 19:24:19',1,'2025-12-29 02:56:52'),(3,1,1,'Dr Yashwanth',NULL,'dr_yashwanth','dr.yashwanth@gmail.com','9876543211','MALE','$2a$10$OUMYhPTqrg.fk5ZJ6NzycOkKCw/2eDvtvLrtCF/MvvFvynO4swC/S',NULL,NULL,1,1,NULL,NULL,NULL,NULL,0,NULL,0,NULL,0,0,1,NULL,NULL,1,'2025-12-17 12:44:25',1,'2025-12-17 12:44:25'),(4,1,1,'Dr','Suma','dr_suma','dr.suma@gmail.com','9879879877','MALE','$2a$10$qDC5A9G00fUsMBbNE3Dwm.fTAdmsi1Brb2H1cKYvcJom3m9X3lvsG',NULL,NULL,1,1,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 12:46:53',1,'2025-12-17 12:46:53');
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
-- Table structure for table `legal_document`
--

DROP TABLE IF EXISTS `legal_document`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `legal_document` (
  `document_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint NOT NULL,
  `document_key` varchar(60) NOT NULL,
  `title` varchar(255) NOT NULL,
  `revision_no` int NOT NULL,
  `content` longtext NOT NULL,
  `applies_to` varchar(20) NOT NULL,
  `is_active` tinyint(1) NOT NULL,
  `effective_from` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`document_id`),
  UNIQUE KEY `uk_legal_doc_key_rev` (`facility_id`,`document_key`,`revision_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `legal_document`
--

LOCK TABLES `legal_document` WRITE;
/*!40000 ALTER TABLE `legal_document` DISABLE KEYS */;
/*!40000 ALTER TABLE `legal_document` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `legal_document_acceptance`
--

DROP TABLE IF EXISTS `legal_document_acceptance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `legal_document_acceptance` (
  `acceptance_id` bigint NOT NULL AUTO_INCREMENT,
  `document_id` bigint NOT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `accepted_at` datetime NOT NULL,
  PRIMARY KEY (`acceptance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `legal_document_acceptance`
--

LOCK TABLES `legal_document_acceptance` WRITE;
/*!40000 ALTER TABLE `legal_document_acceptance` DISABLE KEYS */;
/*!40000 ALTER TABLE `legal_document_acceptance` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_session`
--

LOCK TABLES `login_session` WRITE;
/*!40000 ALTER TABLE `login_session` DISABLE KEYS */;
INSERT INTO `login_session` VALUES (1,'STAFF',1,NULL,'admin@gmail.com','6acbb6c87bf443169b4d96c17a87f37c','2025-12-16 19:23:26','2025-12-17 07:23:26','2025-12-16 20:02:46','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(2,'STAFF',1,NULL,'admin@gmail.com','70ae67b7652b4747a708d9d3d47bdb4c','2025-12-16 20:02:46','2025-12-17 08:02:46','2025-12-16 20:04:30','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(3,'STAFF',1,NULL,'admin@gmail.com','205798f76d7f43d8a47f85ee6ddcd680','2025-12-16 20:04:30','2025-12-17 08:04:30','2025-12-16 20:09:23','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(4,'STAFF',1,NULL,'admin@gmail.com','a2f264e9c304494984ba6101cd2a4a4e','2025-12-16 20:09:23','2025-12-17 08:09:23','2025-12-16 20:09:23','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(5,'STAFF',1,NULL,'admin@gmail.com','605acf5b66f147ba8849e4d3b612dea3','2025-12-16 20:09:23','2025-12-17 08:09:23','2025-12-16 20:18:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(6,'STAFF',1,NULL,'admin@gmail.com','ae0854281d9c4315a5f9726a48b88007','2025-12-16 20:18:02','2025-12-17 08:18:02','2025-12-16 20:28:24','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(7,'STAFF',1,NULL,'admin@gmail.com','44ac33f80206459ea246d750e280915c','2025-12-16 20:28:24','2025-12-17 08:28:24','2025-12-16 21:45:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(8,'STAFF',1,NULL,'admin@gmail.com','43512932a9834724aa55093ceabee588','2025-12-16 21:45:03','2025-12-17 09:45:03','2025-12-16 21:49:09','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(9,'STAFF',1,NULL,'admin@gmail.com','2b393585c9bd4157ad1e7dbdab9f1981','2025-12-16 21:49:09','2025-12-17 09:49:09','2025-12-16 21:52:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(10,'STAFF',1,NULL,'admin@gmail.com','5a46d488c4d74ee1be512b63e56738c1','2025-12-16 21:52:02','2025-12-17 09:52:02','2025-12-16 22:27:57','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(11,'STAFF',1,NULL,'admin@gmail.com','8e883f56f2ac42c0bfc442fea076b4ce','2025-12-16 22:27:57','2025-12-17 10:27:57','2025-12-17 08:37:50','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(12,'STAFF',1,NULL,'admin@gmail.com','220ac74d857845c38375936362c44b1c','2025-12-17 08:37:50','2025-12-17 20:37:50','2025-12-17 12:43:26','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(13,'PATIENT',NULL,1202512161,'16102000.raghu@gmail.com','50e4cf3eb8bc4dac8df7687febedf4cf','2025-12-17 09:17:07','2025-12-18 09:17:07',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(14,'PATIENT',NULL,1202512161,'16102000.raghu@gmail.com','e1854161ca3341adbdd6e7e3937f7e2a','2025-12-17 09:32:39','2025-12-18 09:32:39',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(15,'STAFF',1,NULL,'admin@gmail.com','7cfbb046946444e280359d49406630f2','2025-12-17 12:43:26','2025-12-18 00:43:26','2025-12-18 10:42:26','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(16,'STAFF',1,NULL,'admin@gmail.com','dbcae4faf7ec4928978e0daab9a7d74b','2025-12-18 10:42:26','2025-12-18 22:42:26','2025-12-19 18:05:56','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(17,'STAFF',1,NULL,'admin@gmail.com','e5bea496239a46b98ef4903621b14ad3','2025-12-19 18:05:56','2025-12-20 06:05:56','2025-12-20 11:31:31','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(18,'STAFF',1,NULL,'admin@gmail.com','25a5daa0735a4e7d91b7e62c7364db6d','2025-12-20 11:31:31','2025-12-20 23:31:31','2025-12-21 18:46:52','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(19,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','8008c6fcf3c04b878be0b5b9f0cc123d','2025-12-20 18:49:45','2025-12-21 18:49:45',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(20,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','8d364958a4ef4e398ab754d43ef1b29d','2025-12-20 19:08:51','2025-12-21 19:08:51',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(21,'STAFF',2,NULL,'16102000.raghu@gmail.com','92177798492d4366b86d7b3ea29ef31a','2025-12-20 19:16:42','2025-12-21 07:16:42','2025-12-20 19:17:13','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(22,'STAFF',2,NULL,'16102000.raghu@gmail.com','6a950cfed37c41eb801792169de5dd66','2025-12-20 19:17:13','2025-12-21 07:17:13','2025-12-20 19:36:00','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(23,'STAFF',2,NULL,'16102000.raghu@gmail.com','b5c7826f679d42fa83843174eeb5c30e','2025-12-20 19:36:01','2025-12-21 07:36:01','2025-12-20 19:36:14','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(24,'STAFF',2,NULL,'16102000.raghu@gmail.com','c54cc063dd344d28b2b5bd5bde1ace7f','2025-12-20 19:36:14','2025-12-21 07:36:14','2025-12-20 20:25:07','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(25,'STAFF',2,NULL,'16102000.raghu@gmail.com','3f6232dda386415db0e292b9f44c73b7','2025-12-20 20:25:07','2025-12-21 08:25:07','2025-12-20 20:26:10','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(26,'STAFF',2,NULL,'16102000.raghu@gmail.com','f7333322e52d4c5183bf194bae9fa93f','2025-12-20 20:26:10','2025-12-21 08:26:10','2025-12-20 21:27:02','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(27,'STAFF',2,NULL,'16102000.raghu@gmail.com','9eab5cb688fd4797825f8735e5aa876c','2025-12-20 21:27:02','2025-12-21 09:27:02','2025-12-20 22:27:41','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(28,'STAFF',2,NULL,'16102000.raghu@gmail.com','d6f72e9b85794999a0ebb422afc0c2ab','2025-12-20 22:27:41','2025-12-21 10:27:41','2025-12-20 22:31:38','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(29,'STAFF',2,NULL,'16102000.raghu@gmail.com','6636287003ef4d8c8fd0b212899ebd26','2025-12-20 22:31:38','2025-12-21 10:31:38','2025-12-20 22:33:16','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(30,'STAFF',2,NULL,'16102000.raghu@gmail.com','9f12ef5c62034e6d9ec2f149bdd6eb48','2025-12-20 22:33:16','2025-12-21 10:33:16','2025-12-20 22:34:31','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(31,'STAFF',2,NULL,'16102000.raghu@gmail.com','ae203b1d626847f38eacf3aee8a8f59f','2025-12-20 22:34:31','2025-12-21 10:34:31','2025-12-20 23:05:21','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(32,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','4050499644fe49658958ab5fc8dd73c9','2025-12-20 22:58:07','2025-12-21 22:58:07',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(33,'STAFF',2,NULL,'16102000.raghu@gmail.com','84667582e9d846249f4f64c3986fd3e1','2025-12-20 23:05:21','2025-12-21 11:05:21','2025-12-21 00:00:20','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(34,'STAFF',2,NULL,'16102000.raghu@gmail.com','d52d752498a543e5bbf1e11d7f3a86d1','2025-12-21 00:00:20','2025-12-21 12:00:20','2025-12-21 02:00:40','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(35,'STAFF',2,NULL,'16102000.raghu@gmail.com','3e5277b53d53417d85dc381194fcdef1','2025-12-21 02:00:40','2025-12-21 14:00:40','2025-12-21 02:06:44','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(36,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','ecce4e370a3d47e0954a4c85fa0c9f99','2025-12-21 02:04:23','2025-12-22 02:04:23',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(37,'STAFF',2,NULL,'16102000.raghu@gmail.com','daa029ce47ad47daacaa11834f9260ef','2025-12-21 02:06:44','2025-12-21 14:06:44','2025-12-21 02:35:57','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(38,'STAFF',2,NULL,'16102000.raghu@gmail.com','63639d8e902c4fc196859072e8977ad2','2025-12-21 02:35:57','2025-12-21 14:35:57','2025-12-21 14:13:51','172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(39,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','4381f60db1394c8fb03cb0c9e9da78c4','2025-12-21 02:41:06','2025-12-22 02:41:06',NULL,'172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(40,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','6ccef62cf3c448a5b1186fb13da2bf5c','2025-12-21 02:41:31','2025-12-22 02:41:31',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(41,'STAFF',2,NULL,'16102000.raghu@gmail.com','93374e8d907f4fab9f16b0535f18f409','2025-12-21 14:13:51','2025-12-22 02:13:51','2025-12-21 14:14:11','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(42,'STAFF',2,NULL,'16102000.raghu@gmail.com','076cdcf21bbb4b549507862e1bed8476','2025-12-21 14:14:11','2025-12-22 02:14:11','2025-12-21 18:23:12','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(43,'STAFF',2,NULL,'16102000.raghu@gmail.com','713579b46f5b48daa049266fadade497','2025-12-21 18:23:12','2025-12-22 06:23:12','2025-12-22 08:47:24','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(44,'STAFF',1,NULL,'admin@gmail.com','c19379f16032405daba3be07534e8b5f','2025-12-21 18:46:52','2025-12-22 06:46:52','2025-12-24 13:23:10','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(45,'STAFF',2,NULL,'16102000.raghu@gmail.com','8f5a7687622b4fd892af4feace1e0a2c','2025-12-22 08:47:24','2025-12-22 20:47:24','2025-12-22 08:49:42','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(46,'STAFF',2,NULL,'16102000.raghu@gmail.com','bf42b0650dcf421abaad94fda5ad2424','2025-12-22 08:49:42','2025-12-22 20:49:42','2025-12-22 08:55:18','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(47,'STAFF',2,NULL,'16102000.raghu@gmail.com','c4b6dbd0b9a34edb82a370a407786531','2025-12-22 08:55:18','2025-12-22 20:55:18','2025-12-22 09:11:37','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(48,'STAFF',2,NULL,'16102000.raghu@gmail.com','7952e15d93da494da809257d5a526eeb','2025-12-22 09:11:37','2025-12-22 21:11:37','2025-12-22 09:57:05','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(49,'STAFF',2,NULL,'16102000.raghu@gmail.com','ec3fdd486f6f4fc49ba65c1b5bd93288','2025-12-22 09:57:06','2025-12-22 21:57:06','2025-12-25 11:57:30','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(50,'STAFF',1,NULL,'admin@gmail.com','3b58da21f2c84d8688108b8e705cfc4a','2025-12-24 13:23:11','2025-12-25 01:23:11','2025-12-28 13:42:32','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(51,'STAFF',2,NULL,'16102000.raghu@gmail.com','1bd4d6923b204e5c9feb3b03302fc2cb','2025-12-25 11:57:30','2025-12-25 23:57:30','2025-12-25 12:12:45','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(52,'STAFF',2,NULL,'16102000.raghu@gmail.com','55a44d2cf61b42c7a4db20d255667ba4','2025-12-25 12:12:45','2025-12-26 00:12:45','2025-12-25 12:27:34','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(53,'STAFF',2,NULL,'16102000.raghu@gmail.com','824982f622a04040a93654397f7740d2','2025-12-25 12:27:34','2025-12-26 00:27:34','2025-12-25 13:31:07','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(54,'STAFF',2,NULL,'16102000.raghu@gmail.com','4ff6ef79916c425aaa6c6cb8ac914cfa','2025-12-25 13:31:08','2025-12-26 01:31:08','2025-12-25 15:17:45','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(55,'STAFF',2,NULL,'16102000.raghu@gmail.com','814faa2fc1864144ad0e59fa1e04dd45','2025-12-25 15:17:45','2025-12-26 03:17:45','2025-12-25 17:59:35','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(56,'STAFF',2,NULL,'16102000.raghu@gmail.com','09e401f99f6d4355a37acb71f72a49be','2025-12-25 17:59:36','2025-12-26 05:59:36','2025-12-25 19:58:36','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(57,'STAFF',2,NULL,'16102000.raghu@gmail.com','47f7da9aeff54249b4389806356b5296','2025-12-25 19:58:37','2025-12-26 07:58:37','2025-12-26 09:31:53','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(58,'STAFF',2,NULL,'16102000.raghu@gmail.com','f351e614e5784fe2b0f6a5a0a98c57d6','2025-12-26 09:31:53','2025-12-26 21:31:53','2025-12-26 09:45:18','127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(59,'STAFF',2,NULL,'16102000.raghu@gmail.com','0da7b56434cf4f29bf1840a27480bd7b','2025-12-26 09:45:18','2025-12-26 21:45:18','2025-12-26 10:34:36','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(60,'STAFF',2,NULL,'16102000.raghu@gmail.com','b4d515aca5b04fb4a85bee9b6b58790e','2025-12-26 10:34:36','2025-12-26 22:34:36','2025-12-26 11:13:28','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(61,'STAFF',2,NULL,'16102000.raghu@gmail.com','f7330ffb55324d2d9823a083a816cb5c','2025-12-26 11:13:28','2025-12-26 23:13:28','2025-12-27 10:54:01','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(62,'STAFF',2,NULL,'16102000.raghu@gmail.com','398aeec28cde42a1aa47dc4c00385d46','2025-12-27 10:54:02','2025-12-27 22:54:02','2025-12-27 11:51:10','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(63,'STAFF',2,NULL,'16102000.raghu@gmail.com','8ec25d3b5ddd4e7db43f1a92b6469aa2','2025-12-27 11:51:10','2025-12-27 23:51:10','2025-12-28 00:15:20','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(64,'STAFF',2,NULL,'16102000.raghu@gmail.com','c58723a26bb1468fb8264b00dffb3334','2025-12-28 00:15:20','2025-12-28 12:15:20','2025-12-28 12:09:56','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(65,'STAFF',2,NULL,'16102000.raghu@gmail.com','acc8318928624f7bac3eaa2082b600c3','2025-12-28 12:09:56','2025-12-29 00:09:56','2025-12-28 13:41:44','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(66,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','18768cbcf8e1448fa46129ebbc462941','2025-12-28 13:07:28','2025-12-29 13:07:28',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(67,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a06fa323c89c4fde8e991d094ac72adf','2025-12-28 13:07:37','2025-12-29 13:07:37',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(68,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','02e33577d69e4db7ad6efdfe5c1f3519','2025-12-28 13:22:39','2025-12-29 13:22:39',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(69,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','0ab641676bdf45d98f50846a368c73b6','2025-12-28 13:22:47','2025-12-29 13:22:47',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(70,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','336bf280aa3240e8b7805cebe7723c4d','2025-12-28 13:23:34','2025-12-29 13:23:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(71,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','c74b485fb9a44e498a4c918aefb70dcc','2025-12-28 13:31:24','2025-12-29 13:31:24',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(72,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','c937c4bb185745fca576b460ceb18fc6','2025-12-28 13:31:24','2025-12-29 13:31:24',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(73,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','5eae5f648df549b7b023c525926784dd','2025-12-28 13:31:27','2025-12-29 13:31:27',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(74,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','fada387468ac4acbb5c4492be1ff389d','2025-12-28 13:31:29','2025-12-29 13:31:29',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(75,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e6ef82cd277f4c26a6b40c8228e12e2f','2025-12-28 13:31:34','2025-12-29 13:31:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(76,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e1d47035399847879b049bf693d96beb','2025-12-28 13:31:40','2025-12-29 13:31:40',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(77,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','14f933e3e12c49a2bea8c46c5be904f4','2025-12-28 13:31:54','2025-12-29 13:31:54',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(78,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','bf610d7a656746dabf8e83b18e567d85','2025-12-28 13:32:01','2025-12-29 13:32:01',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(79,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e776ac6b7e8b43239363123bb7b3a197','2025-12-28 13:32:28','2025-12-29 13:32:28',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(80,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','6e95a8771f4f4f24a7934b22d24e9abc','2025-12-28 13:32:29','2025-12-29 13:32:29',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(81,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','79c1c821e3b94a20b7d0ae4648f87cce','2025-12-28 13:32:32','2025-12-29 13:32:32',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(82,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','8f7540baefeb4c6ebdc4a0e3d6379789','2025-12-28 13:32:35','2025-12-29 13:32:35',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(83,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','008095f2abf54530b7c369322c37f744','2025-12-28 13:33:34','2025-12-29 13:33:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(84,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','3fe2429fdc69406cbd3de926a9f9a25c','2025-12-28 13:33:56','2025-12-29 13:33:56',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(85,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e486700a7c1847a7b0f74b7ef0d009de','2025-12-28 13:39:21','2025-12-29 13:39:21',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(86,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','80468db2b6aa46888b60f8884ba50946','2025-12-28 13:39:21','2025-12-29 13:39:21',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(87,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a6d1e6e0bd69478bb24c530764b6138a','2025-12-28 13:39:41','2025-12-29 13:39:41',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(88,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a90373a195224b0c9660d8dcc55bf138','2025-12-28 13:40:03','2025-12-29 13:40:03',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(89,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','1ab5bfa67a8d43c7a51bf6adc9b3766f','2025-12-28 13:40:39','2025-12-29 13:40:39',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(90,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','2709eacd8b594636ade2d6fa6c88e663','2025-12-28 13:40:53','2025-12-29 13:40:53',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(91,'STAFF',2,NULL,'16102000.raghu@gmail.com','4b40beda6912413bae9cb522db8841ad','2025-12-28 13:41:44','2025-12-29 01:41:44','2025-12-29 02:56:33','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(92,'STAFF',1,NULL,'admin@gmail.com','34ef977b972b4d0c8727655383f44707','2025-12-28 13:42:32','2025-12-29 01:42:32','2025-12-28 15:13:18','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(93,'STAFF',1,NULL,'admin@gmail.com','5fd509815b91426bb89a58139cb921e4','2025-12-28 15:13:18','2025-12-29 03:13:18','2025-12-28 19:47:25','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(96,'STAFF',1,NULL,'admin@gmail.com','014743b173bc437e9c2ebacb9a12449c','2025-12-28 19:47:25','2025-12-29 07:47:25','2025-12-28 19:59:49','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(97,'STAFF',1,NULL,'admin@gmail.com','91ecd5a1150f4b2d8c27b5abae9f395c','2025-12-28 19:59:49','2025-12-29 07:59:49','2025-12-29 09:14:38','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(98,'STAFF',2,NULL,'16102000.raghu2@gmail.com','0dc2acb18eb34fd98a3efb42fc115bda','2025-12-29 02:56:33','2025-12-29 14:56:33',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(99,'STAFF',1,NULL,'admin@gmail.com','db125a452ce94bb2b79ec3e8a20ac597','2025-12-29 09:14:38','2025-12-29 21:14:38','2025-12-29 09:20:46','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(100,'STAFF',1,NULL,'admin@gmail.com','76c178173bb84200b7eeb535f41d71e4','2025-12-29 09:20:46','2025-12-29 21:20:46','2025-12-29 09:24:24','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(101,'STAFF',1,NULL,'admin@gmail.com','a22d57e101f4422ca10207d2dd50e62f','2025-12-29 09:24:24','2025-12-29 21:24:24','2025-12-29 11:51:52','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(102,'STAFF',1,NULL,'admin@gmail.com','1dddbea2a15548b692fde4ef5a6877da','2025-12-29 11:51:52','2025-12-29 23:51:52','2025-12-29 11:57:54','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(103,'STAFF',1,NULL,'admin@gmail.com','778a6a50942a4c7e886c7d8157daafbd','2025-12-29 11:57:54','2025-12-29 23:57:54',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL);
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
-- Table structure for table `messaging_template`
--

DROP TABLE IF EXISTS `messaging_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `messaging_template` (
  `template_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `template_key` varchar(120) NOT NULL,
  `subject` text,
  `content` text NOT NULL,
  PRIMARY KEY (`template_id`),
  UNIQUE KEY `uk_facility_template` (`facility_id`,`template_key`),
  KEY `idx_template_key` (`template_key`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `messaging_template`
--

LOCK TABLES `messaging_template` WRITE;
/*!40000 ALTER TABLE `messaging_template` DISABLE KEYS */;
INSERT INTO `messaging_template` VALUES (1,NULL,'account-setup.patient.email-template','Complete Your Account Setup','<html>\r\n<body>\r\n    <p>Dear [(${patientName})],</p>\r\n    <p>Thank you for choosing our healthcare services. Please complete your account setup by clicking the link below:</p>\r\n    <p><a href=\"[(${accountSetupLink})]\">Complete Account Setup</a></p>\r\n    <p>This link will expire on [(${expiresAt})].</p>\r\n    <p>If you have any questions, please contact us.</p>\r\n    <p>Best regards,<br>Healthcare Team</p>\r\n</body>\r\n</html>\r\n'),(2,NULL,'account-setup.patient.sms-template',NULL,'Dear [(${patientName})], complete your account setup: [(${accountSetupLink})] - Expires: [(${expiresAt})]\r\n'),(3,NULL,'account-setup.patient.whatsapp-template',NULL,'Hello [(${patientName})]! \r\n\r\nWelcome to our healthcare services. Please complete your account setup:\r\n[(${accountSetupLink})]\r\n\r\nLink expires: [(${expiresAt})]\r\n'),(4,NULL,'account-setup.staff.email-template','Welcome to the Team - Complete Your Account Setup','<html>\r\n<body>\r\n    <p>Hello [(${staffName})],</p>\r\n    <p>Welcome to our team! Please complete your account setup by clicking the link below:</p>\r\n    <p><a href=\"[(${accountSetupLink})]\">Complete Account Setup</a></p>\r\n    <p>This link will expire on [(${expiresAt})].</p>\r\n    <p>Best regards,<br>The Team</p>\r\n</body>\r\n</html>\r\n'),(5,NULL,'account-setup.staff.sms-template',NULL,'Hi [(${staffName})], welcome to the team! Set up your account: [(${accountSetupLink})] - Expires: [(${expiresAt})]\r\n'),(6,NULL,'account-setup.staff.whatsapp-template',NULL,'Hello [(${staffName})]! ?\r\n\r\nWelcome to our team! Please complete your account setup:\r\n[(${accountSetupLink})]\r\n\r\nLink expires: [(${expiresAt})]\r\n');
/*!40000 ALTER TABLE `messaging_template` ENABLE KEYS */;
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
  `branch_id` bigint DEFAULT NULL,
  `pati_name` varchar(100) DEFAULT NULL,
  `pati_profile_picture_url` varchar(255) DEFAULT NULL,
  `pati_hospital_no` varchar(20) DEFAULT NULL,
  `pati_dob` date DEFAULT NULL,
  `pati_age` smallint DEFAULT NULL,
  `pati_occupation` varchar(50) DEFAULT NULL,
  `pati_address_line_1` varchar(100) DEFAULT NULL,
  `pati_address_line_2` varchar(100) DEFAULT NULL,
  `pati_pincode` varchar(10) DEFAULT NULL,
  `pati_city` varchar(50) DEFAULT NULL,
  `pati_state` varchar(50) DEFAULT NULL,
  `pati_country` varchar(50) DEFAULT NULL,
  `pati_phone_primary` varchar(15) DEFAULT NULL,
  `pati_is_phone_verified` tinyint(1) DEFAULT NULL,
  `pati_phone_verified_at` datetime DEFAULT NULL,
  `pati_phone_secondary` varchar(15) DEFAULT NULL,
  `pati_whatsapp_no` varchar(15) DEFAULT NULL,
  `pati_email` varchar(40) DEFAULT NULL,
  `pati_is_email_verified` tinyint(1) DEFAULT NULL,
  `pati_email_verified_at` datetime DEFAULT NULL,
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
  `pati_risk_factors` text,
  `pati_plan_of_management` text,
  `pati_pregnancy_status` tinyint DEFAULT NULL,
  `pati_menstrual_cycle` varchar(15) DEFAULT NULL,
  `pati_basic_comments` text,
  `pati_consultant_incharge` varchar(40) DEFAULT NULL,
  `pati_password_hash` varchar(255) DEFAULT NULL,
  `pati_init_password_changed` tinyint DEFAULT NULL,
  `tac_accepted` tinyint(1) DEFAULT NULL,
  `tac_accepted_at` datetime DEFAULT NULL,
  `consent_accepted_version` int DEFAULT NULL,
  `consent_accepted_at` datetime DEFAULT NULL,
  `account_setup_completed` tinyint DEFAULT NULL,
  `onboarding_completed` tinyint DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient`
--

LOCK TABLES `patient` WRITE;
/*!40000 ALTER TABLE `patient` DISABLE KEYS */;
INSERT INTO `patient` VALUES (1202512161,1,1,'Sahana','data/patient-profile-pictures/733f81fafeb84254b958ece59f111b16.png','123456789','1999-12-31',25,NULL,'#123 Vijayanagar',NULL,'571101','Banglore','Karnataka','India','6363703772',NULL,NULL,NULL,'9876543210','16102000.raghu2@gmail.com',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'$2a$10$iWx1sSqtzPmYhbkek6lFxe1OukP4Hi/3Ek8ucYJwcCnbTmT47IQQ2',NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-16 19:25:43',2,'2025-12-22 09:11:09'),(1202512171,1,1,'Sample Patient',NULL,NULL,'1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879877',NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:00:44',1,'2025-12-17 13:00:44'),(1202512172,1,1,'Sample Patient',NULL,'sdfsdfsdf','1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879878',NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:01:10',1,'2025-12-17 13:01:10'),(1202512173,1,1,'Sample Patient',NULL,'fdsfdsf','1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879879',NULL,NULL,NULL,'9879879878',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:02:37',1,'2025-12-17 13:02:37'),(1202512174,1,1,'sdfsdfs',NULL,'sdsdfdsdsfs','1999-12-31',25,NULL,'sdfdsfsdf','sdfsfsdf','987987','sdfsdffsdfsdf','sdfsdfsdf','sdfsdfdf','9879879874',NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:04:33',1,'2025-12-17 13:04:33'),(1202512201,1,1,'Sanjana',NULL,'1234560','1999-12-31',25,NULL,'Kempegowdana Koppalu',NULL,'571104','Bannur','Karnataka','India','6363703778',NULL,NULL,NULL,'6363703778','raghavendra.kj@bluecrimson.in',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-20 11:32:45',1,'2025-12-20 11:32:45'),(1202512202,1,1,'sdfsfsdf',NULL,'12345608','1999-12-31',25,NULL,'Kempegowdana Koppalu','Opposite Shankaramutt, Shankarapuram','571101','Mysuru','Karnataka','India','6363703775',NULL,NULL,NULL,'6363703775','16102000.raghu2@gmail.com',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'$2a$10$d7yK29iPmMVSDs6fR54OSulw8NmUspka7P1/WJKWEuQeuNu4Bg7S.',NULL,1,'2025-12-21 02:41:06',NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-20 18:48:13',1,'2025-12-21 02:41:06'),(1202512281,1,1,'Sanjana',NULL,'123456087','1999-12-31',25,NULL,'Kempegowdana Koppalu','Opposite Shankaramutt, Shankarapuram','571104','Bannur','Karnataka','India','6363703776',0,NULL,'9845679324','6363703772','16102000.raghu@gmail.com',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,2,'2025-12-28 12:12:11',2,'2025-12-28 13:31:24');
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
  `purp_report_original_name` varchar(45) DEFAULT NULL,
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
INSERT INTO `permission` VALUES ('doctor_availability_create','Create doctor availability','Create availability slots for doctors.',4,'doctor_management',NULL,NULL,NULL,NULL,NULL),('doctor_availability_delete','Delete doctor availability','Delete availability slots for doctors.',6,'doctor_management','[\"doctor_availability_create\"]',NULL,NULL,NULL,NULL),('doctor_availability_edit','Edit doctor availability','Edit availability slots for doctors.',5,'doctor_management','[\"doctor_availability_create\"]',NULL,NULL,NULL,NULL),('doctor_nonworking_days_create','Create doctor non-working days','Create non-working days for doctors.',1,'doctor_management',NULL,NULL,NULL,NULL,NULL),('doctor_nonworking_days_delete','Delete doctor non-working days','Delete non-working days for doctors.',3,'doctor_management','[\"doctor_nonworking_days_create\"]',NULL,NULL,NULL,NULL),('doctor_nonworking_days_edit','Edit doctor non-working days','Edit non-working days for doctors.',2,'doctor_management','[\"doctor_nonworking_days_create\"]',NULL,NULL,NULL,NULL),('doctor_unavailability_create','Doctor Unavailability Create','Doctor Unavailability Create',1,'doctor_unavailability_management',NULL,NULL,NULL,NULL,NULL),('doctor_unavailability_edit','Doctor unavailability Edit','Doctor Unavailability Edit',1,'doctor_unavailability_management',NULL,NULL,NULL,NULL,NULL),('email_config_edit','Edit email configuration','Edit email configuration settings.',2,'email_settings','[\"email_config_view\"]',NULL,NULL,NULL,NULL),('email_config_view','View email configuration','View email configuration settings.',1,'email_settings',NULL,NULL,NULL,NULL,NULL),('email_template_create','Create email templates','Create new email templates.',4,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_edit','Edit email templates','Edit existing email templates.',5,'email_settings','[\"email_template_view\"]',NULL,NULL,NULL,NULL),('email_template_view','View email templates','View email templates.',3,'email_settings',NULL,NULL,NULL,NULL,NULL),('facility_holiday_create','Create facility holiday','Create facility holidays.',3,'facility_settings','[\"facility_settings_view\"]',NULL,NULL,NULL,NULL),('facility_holiday_delete','Delete facility holiday','Delete facility holidays.',5,'facility_settings','[\"facility_holiday_create\"]',NULL,NULL,NULL,NULL),('facility_holiday_edit','Edit facility holiday','Edit facility holidays.',4,'facility_settings','[\"facility_holiday_create\"]',NULL,NULL,NULL,NULL),('facility_settings_edit','Edit facility settings','Edit facility profile and settings.',2,'facility_settings','[\"facility_settings_view\"]',NULL,NULL,NULL,NULL),('facility_settings_view','View facility details','View facility profile and core details.',1,'facility_settings',NULL,NULL,NULL,NULL,NULL),('notification_channel_create','Create notification channel','Create notification channels.',1,'notification_management',NULL,NULL,NULL,NULL,NULL),('notification_channel_deactivate','Deactivate notification channel','Deactivate notification channels.',3,'notification_management','[\"notification_channel_create\"]',NULL,NULL,NULL,NULL),('notification_channel_edit','Edit notification channel','Edit notification channels.',2,'notification_management','[\"notification_channel_create\"]',NULL,NULL,NULL,NULL),('online_appointments_cancel','Cancel appointments','Cancel online appointments.',5,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_create','Create appointments','Create online appointments.',2,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_edit','Edit appointments','Edit online appointments.',3,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_reschedule','Reschedule appointments','Reschedule online appointments.',4,'online_appointments','[\"online_appointments_view\"]',NULL,NULL,NULL,NULL),('online_appointments_view','View appointments','View online appointments.',1,'online_appointments',NULL,NULL,NULL,NULL,NULL),('patient_create','Create patients','Register new patients.',2,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_deactivate','Deactivate patients','Deactivate patient records when required.',4,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_edit','Edit patients','Edit patient information.',3,'patient_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('patient_view','View patients','View patient profiles and details.',1,'patient_management',NULL,NULL,NULL,NULL,NULL),('report_create','Create report','Upload patient reports.',1,'report_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('report_deactivate','Deactivate report','Deactivate patient reports.',3,'report_management','[\"report_create\"]',NULL,NULL,NULL,NULL),('report_edit','Edit report','Edit patient reports.',2,'report_management','[\"report_create\"]',NULL,NULL,NULL,NULL),('role_create','Create roles','Create roles.',2,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_deactivate','Deactivate roles','Deactivate roles.',4,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_edit','Edit roles','Edit existing roles.',3,'role_management','[\"role_view\"]',NULL,NULL,NULL,NULL),('role_view','View roles','View roles and their permissions.',1,'role_management',NULL,NULL,NULL,NULL,NULL),('sms_config_edit','Edit SMS configuration','Edit SMS configuration settings.',2,'sms_settings','[\"sms_config_view\"]',NULL,NULL,NULL,NULL),('sms_config_view','View SMS configuration','View SMS configuration settings.',1,'sms_settings',NULL,NULL,NULL,NULL,NULL),('sms_template_create','Create SMS templates','Create new SMS templates.',4,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_edit','Edit SMS templates','Edit existing SMS templates.',5,'sms_settings','[\"sms_template_view\"]',NULL,NULL,NULL,NULL),('sms_template_view','View SMS templates','View SMS templates.',3,'sms_settings',NULL,NULL,NULL,NULL,NULL),('staff_create','Create staff','Create staff profiles.',2,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_deactivate','Deactivate staff','Deactivate staff profiles.',4,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_edit','Edit staff','Edit staff profiles.',3,'staff_management','[\"staff_view\"]',NULL,NULL,NULL,NULL),('staff_view','View staff','View staff profiles.',1,'staff_management',NULL,NULL,NULL,NULL,NULL),('visit_create','Create visit','Create patient visits.',1,'visit_management','[\"patient_view\"]',NULL,NULL,NULL,NULL),('visit_edit','Edit visit','Edit patient visits.',2,'visit_management','[\"visit_create\"]',NULL,NULL,NULL,NULL),('whatsapp_config_edit','Edit WhatsApp configuration','Edit WhatsApp configuration settings.',2,'whatsapp_settings','[\"whatsapp_config_view\"]',NULL,NULL,NULL,NULL),('whatsapp_config_view','View WhatsApp configuration','View WhatsApp configuration settings.',1,'whatsapp_settings',NULL,NULL,NULL,NULL,NULL),('whatsapp_template_create','Create WhatsApp templates','Create new WhatsApp templates.',4,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_edit','Edit WhatsApp templates','Edit existing WhatsApp templates.',5,'whatsapp_settings','[\"whatsapp_template_view\"]',NULL,NULL,NULL,NULL),('whatsapp_template_view','View WhatsApp templates','View WhatsApp templates.',3,'whatsapp_settings',NULL,NULL,NULL,NULL,NULL);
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
INSERT INTO `permission_group` VALUES ('patient_management','Patient management',10,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('online_appointments','Online appointments',20,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('staff_management','Staff management',30,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('role_management','Role management',40,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('facility_settings','Facility settings',50,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('email_settings','Email settings & templates',60,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('sms_settings','SMS settings & templates',70,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('whatsapp_settings','WhatsApp settings & templates',80,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('doctor_management','Doctor management',90,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('visit_management','Visit management',100,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('report_management','Report management',110,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('notification_management','Notification management',120,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),('doctor_availability_management','Doctor Availability Management',90,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL);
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
) ENGINE=InnoDB AUTO_INCREMENT=1803 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_type_permission`
--

LOCK TABLES `role_type_permission` WRITE;
/*!40000 ALTER TABLE `role_type_permission` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=86 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff_role_permission`
--

LOCK TABLES `staff_role_permission` WRITE;
/*!40000 ALTER TABLE `staff_role_permission` DISABLE KEYS */;
INSERT INTO `staff_role_permission` VALUES (1,1,'email_config_edit',NULL),(2,1,'email_config_view',NULL),(3,1,'email_template_create',NULL),(4,1,'email_template_edit',NULL),(5,1,'email_template_view',NULL),(6,1,'facility_settings_edit',NULL),(7,1,'facility_settings_view',NULL),(8,1,'online_appointments_cancel',NULL),(9,1,'online_appointments_create',NULL),(10,1,'online_appointments_edit',NULL),(11,1,'online_appointments_reschedule',NULL),(12,1,'online_appointments_view',NULL),(13,1,'patient_create',NULL),(14,1,'patient_deactivate',NULL),(15,1,'patient_edit',NULL),(16,1,'patient_view',NULL),(17,1,'role_create',NULL),(18,1,'role_deactivate',NULL),(19,1,'role_edit',NULL),(20,1,'role_view',NULL),(21,1,'sms_config_edit',NULL),(22,1,'sms_config_view',NULL),(23,1,'sms_template_create',NULL),(24,1,'sms_template_edit',NULL),(25,1,'sms_template_view',NULL),(26,1,'staff_create',NULL),(27,1,'staff_deactivate',NULL),(28,1,'staff_edit',NULL),(29,1,'staff_view',NULL),(30,1,'whatsapp_config_edit',NULL),(31,1,'whatsapp_config_view',NULL),(32,1,'whatsapp_template_create',NULL),(33,1,'whatsapp_template_edit',NULL),(34,1,'whatsapp_template_view',NULL),(35,2,'patient_view',NULL),(36,2,'patient_create',NULL),(37,2,'patient_edit',NULL),(38,2,'patient_deactivate',NULL),(39,2,'online_appointments_view',NULL),(40,2,'online_appointments_create',NULL),(41,2,'online_appointments_edit',NULL),(42,2,'online_appointments_reschedule',NULL),(43,2,'online_appointments_cancel',NULL),(44,3,'email_config_edit',NULL),(45,3,'email_config_view',NULL),(46,3,'email_template_create',NULL),(47,3,'email_template_edit',NULL),(48,3,'email_template_view',NULL),(49,3,'facility_settings_edit',NULL),(50,3,'facility_settings_view',NULL),(51,3,'online_appointments_cancel',NULL),(52,3,'online_appointments_create',NULL),(53,3,'online_appointments_edit',NULL),(54,3,'online_appointments_reschedule',NULL),(55,3,'online_appointments_view',NULL),(56,3,'patient_create',NULL),(57,3,'patient_deactivate',NULL),(58,3,'patient_edit',NULL),(59,3,'patient_view',NULL),(60,3,'role_create',NULL),(61,3,'role_deactivate',NULL),(62,3,'role_edit',NULL),(63,3,'role_view',NULL),(64,3,'sms_config_edit',NULL),(65,3,'sms_config_view',NULL),(66,3,'sms_template_create',NULL),(67,3,'sms_template_edit',NULL),(68,3,'sms_template_view',NULL),(69,3,'staff_create',NULL),(70,3,'staff_deactivate',NULL),(71,3,'staff_edit',NULL),(72,3,'staff_view',NULL),(73,3,'whatsapp_config_edit',NULL),(74,3,'whatsapp_config_view',NULL),(75,3,'whatsapp_template_create',NULL),(76,3,'whatsapp_template_edit',NULL),(77,3,'whatsapp_template_view',NULL),(78,1,'doctor_unavailability_edit',NULL),(79,1,'doctor_unavailability_create',NULL),(80,1,'doctor_availability_create',NULL),(81,1,'doctor_availability_edit',NULL),(82,2,'doctor_unavailability_edit',NULL),(83,2,'doctor_unavailability_create',NULL),(84,2,'doctor_availability_create',NULL),(85,2,'doctor_availability_edit',NULL);
/*!40000 ALTER TABLE `staff_role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_password`
--

DROP TABLE IF EXISTS `user_password`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_password` (
  `password_id` bigint NOT NULL AUTO_INCREMENT,
  `user_type` varchar(20) NOT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `password_type` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL,
  `expires_at` datetime NOT NULL,
  `is_active` tinyint(1) NOT NULL,
  PRIMARY KEY (`password_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_password`
--

LOCK TABLES `user_password` WRITE;
/*!40000 ALTER TABLE `user_password` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_password` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `verification`
--

DROP TABLE IF EXISTS `verification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification` (
  `verification_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint NOT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `intent` varchar(50) NOT NULL,
  `email` varchar(60) DEFAULT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `phone_otp_channel` varchar(20) DEFAULT NULL,
  `code_hash` varchar(255) NOT NULL,
  `expires_at` datetime NOT NULL,
  `status` varchar(20) NOT NULL,
  `attempts` int NOT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`verification_id`),
  KEY `idx_verification_facility_staff` (`facility_id`,`staff_id`),
  KEY `idx_verification_facility_patient` (`facility_id`,`patient_id`),
  KEY `idx_verification_ip_created` (`ip_address`,`created_at`),
  KEY `idx_verification_email_created` (`email`,`created_at`),
  KEY `idx_verification_phone_created` (`phone`,`created_at`),
  KEY `idx_verification_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `verification`
--

LOCK TABLES `verification` WRITE;
/*!40000 ALTER TABLE `verification` DISABLE KEYS */;
INSERT INTO `verification` VALUES (1,1,2,NULL,'EMAIL_VERIFICATION','16102000.raghu@gmail.com',NULL,NULL,'$2a$10$WqGFA4g/FGr6Nw1BVzukX.LW8.ei7kTNHHdF8EcPfX9R9/46Q.QwW','2025-12-26 10:35:35','VERIFIED',0,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2025-12-26 10:25:35','2025-12-26 10:26:14'),(2,1,2,NULL,'PHONE_VERIFICATION',NULL,'9876543210','WHATSAPP','$2a$10$tMK0OvhC8a0dVLshV5NfU.6Z6NRP4N175/XyoPjsw6VvRIjCTNZ/S','2025-12-26 10:44:51','VERIFIED',0,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2025-12-26 10:34:51','2025-12-26 10:35:17'),(3,1,2,NULL,'EMAIL_VERIFICATION','16102000.raghu@gmail.com',NULL,NULL,'$2a$10$6CdqRDcsCmerHfJ7GgcdDu3L.delOYBfmTsOF9X7gkS4Y7jzNKKVm','2025-12-26 11:24:21','VERIFIED',0,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2025-12-26 11:14:21','2025-12-26 11:15:01');
/*!40000 ALTER TABLE `verification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `verification_code`
--

DROP TABLE IF EXISTS `verification_code`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification_code` (
  `verification_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint NOT NULL,
  `email` varchar(60) DEFAULT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `phone_otp_channel` varchar(20) NOT NULL,
  `verification_intent` varchar(50) NOT NULL,
  `code` varchar(255) NOT NULL,
  `expires_at` datetime NOT NULL,
  `status` varchar(20) NOT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` text,
  `attempts` int DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`verification_id`),
  KEY `idx_verification_email` (`email`),
  KEY `idx_verification_phone` (`phone`),
  KEY `idx_verification_facility` (`facility_id`),
  KEY `idx_verification_expires_status` (`expires_at`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `verification_code`
--

LOCK TABLES `verification_code` WRITE;
/*!40000 ALTER TABLE `verification_code` DISABLE KEYS */;
INSERT INTO `verification_code` VALUES (6,1,'16102000.raghu@gmail.com',NULL,'EMAIL','EMAIL_VERIFICATION','$2a$10$xMu.JZfHDlk66P1HTYIavuRNjbrMFwhGmIr4tJfi/vEQCcf8D6GkK','2025-12-22 09:10:16','VERIFIED','172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'2025-12-22 09:00:16','2025-12-22 09:00:38'),(7,1,NULL,'9876543210','SMS','PHONE_VERIFICATION','$2a$10$uVraddfluOamD7tTlCvBx.6G0zkd1X8Ju/xkpP79MxL.sr2j8rRXC','2025-12-22 09:10:44','EXPIRED','172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'2025-12-22 09:00:44','2025-12-22 09:00:44'),(8,1,NULL,'9876543210','SMS','PHONE_VERIFICATION','$2a$10$n0U2Y6iNOgWczknJMeAg8eeNWyG.RQ1O.J.mpQtO2oR77uaTMOMD.','2025-12-22 09:11:27','VERIFIED','172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'2025-12-22 09:01:27','2025-12-22 09:01:47'),(9,1,'16102000.raghu@gmail.com',NULL,'EMAIL','PASSWORD_RESET','$2a$10$pCUsMnEVp2OhmrH9iwu6AudnfQoCCmzzHGqaYVp9YzqOfend3zyyK','2025-12-22 09:20:18','PENDING','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'2025-12-22 09:10:18','2025-12-22 09:10:18'),(10,1,NULL,'6363703772','SMS','PASSWORD_RESET','$2a$10$cFFBH5tlVAz9AM2638SZgO11urWEajnCO9HsbySECpvhgC/Bu884m','2025-12-22 09:20:33','EXPIRED','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'2025-12-22 09:10:33','2025-12-22 09:11:09');
/*!40000 ALTER TABLE `verification_code` ENABLE KEYS */;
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
  `page_version` int NOT NULL DEFAULT '1',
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
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `webpage`
--

LOCK TABLES `webpage` WRITE;
/*!40000 ALTER TABLE `webpage` DISABLE KEYS */;
INSERT INTO `webpage` VALUES (1,1,'about-us',1,'About Us',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(2,1,'refund-policy',1,'Refund Policy',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(3,1,'contact-us',1,'Contact Us',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(4,1,'terms-of-service',1,'Terms of Service',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(5,1,'privacy-policy',1,'Privacy Policy',NULL,'','2025-12-16 19:23:05',NULL,'2025-12-16 19:23:05',NULL),(6,1,'terms-conditions',1,'Terms and Conditions',NULL,'<div class=\"legal-document\">\r\n    <p class=\"last-updated\">Last Updated: December 2024</p>\r\n    \r\n    <section>\r\n        <h2>1. Acceptance of Terms</h2>\r\n        <p>By accessing and using our clinic management platform, you accept and agree to be bound by these Terms and Conditions. If you do not agree to these terms, please do not use our services.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>2. Description of Services</h2>\r\n        <p>Our platform provides healthcare management services including but not limited to:</p>\r\n        <ul>\r\n            <li>Online appointment scheduling and management</li>\r\n            <li>Patient health records management</li>\r\n            <li>Communication between patients and healthcare providers</li>\r\n            <li>Prescription and treatment tracking</li>\r\n            <li>Payment processing for healthcare services</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>3. User Responsibilities</h2>\r\n        <p>As a user of our platform, you agree to:</p>\r\n        <ul>\r\n            <li>Provide accurate and complete information during registration</li>\r\n            <li>Maintain the confidentiality of your account credentials</li>\r\n            <li>Notify us immediately of any unauthorized use of your account</li>\r\n            <li>Use the platform only for lawful purposes</li>\r\n            <li>Not attempt to interfere with or disrupt the platform\'s functionality</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>4. Healthcare Disclaimer</h2>\r\n        <p>The information provided through our platform is for general informational purposes and should not be considered as a substitute for professional medical advice, diagnosis, or treatment. Always seek the advice of your physician or other qualified health provider with any questions you may have regarding a medical condition.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>5. Appointment and Cancellation Policy</h2>\r\n        <p>Users must adhere to the appointment scheduling and cancellation policies set by individual healthcare providers. Failure to show up for appointments without prior notice may result in cancellation fees as determined by the healthcare provider.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>6. Payment Terms</h2>\r\n        <p>Payment for services is due as specified by your healthcare provider. We accept various payment methods as indicated on our platform. All fees are non-refundable unless otherwise stated in our Refund Policy.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>7. Intellectual Property</h2>\r\n        <p>All content, features, and functionality of the platform, including text, graphics, logos, and software, are the exclusive property of our organization and are protected by intellectual property laws.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>8. Limitation of Liability</h2>\r\n        <p>To the fullest extent permitted by law, we shall not be liable for any indirect, incidental, special, consequential, or punitive damages arising from your use of or inability to use our services.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>9. Changes to Terms</h2>\r\n        <p>We reserve the right to modify these terms at any time. Changes will be effective immediately upon posting on this page. Your continued use of the platform after changes constitutes acceptance of the new terms.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>10. Governing Law</h2>\r\n        <p>These Terms and Conditions shall be governed by and construed in accordance with the laws of the jurisdiction in which our organization operates.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>11. Contact Information</h2>\r\n        <p>For any questions regarding these Terms and Conditions, please contact us through our Contact Us page.</p>\r\n    </section>\r\n</div>\r\n','2025-12-28 22:56:57',NULL,'2025-12-28 22:56:57',NULL),(7,1,'patient-consent',1,'Terms and Conditions',NULL,'<div class=\"consent-document\">\r\n    <p class=\"document-version\">Version 1.0 | Effective: December 2024</p>\r\n    \r\n    <section class=\"intro\">\r\n        <p>Please read this consent form carefully before using our healthcare platform and services. By accepting this consent, you acknowledge that you have read, understood, and agree to the terms outlined below.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>1. General Consent for Treatment</h2>\r\n        <p>I hereby consent to receive healthcare services, examinations, treatments, and procedures as deemed necessary by my healthcare provider. I understand that:</p>\r\n        <ul>\r\n            <li>All medical procedures carry some degree of risk</li>\r\n            <li>My healthcare provider will explain the nature, benefits, and risks of proposed treatments</li>\r\n            <li>I have the right to ask questions and seek clarification at any time</li>\r\n            <li>I may withdraw my consent at any time, subject to any consequences explained by my provider</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>2. Consent for Data Collection and Use</h2>\r\n        <p>I consent to the collection, storage, and use of my personal and health information for the following purposes:</p>\r\n        <ul>\r\n            <li><strong>Healthcare Services:</strong> To provide, coordinate, and manage my healthcare</li>\r\n            <li><strong>Communication:</strong> To contact me regarding appointments, treatments, health updates, and reminders</li>\r\n            <li><strong>Billing:</strong> To process payments and manage my account</li>\r\n            <li><strong>Quality Improvement:</strong> To analyze and improve healthcare services (in anonymized form)</li>\r\n            <li><strong>Legal Compliance:</strong> To comply with applicable laws and regulations</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>3. Electronic Communication Consent</h2>\r\n        <p>I consent to receive communications through electronic means including:</p>\r\n        <ul>\r\n            <li>Email for appointment reminders and health information</li>\r\n            <li>SMS/Text messages for appointment confirmations and urgent notifications</li>\r\n            <li>WhatsApp messages for communication with healthcare providers</li>\r\n            <li>Push notifications from the mobile application</li>\r\n        </ul>\r\n        <p>I understand that electronic communications may not be fully secure and accept any associated risks.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>4. Telemedicine Consent</h2>\r\n        <p>If using telemedicine services, I understand and consent that:</p>\r\n        <ul>\r\n            <li>Telemedicine consultations are conducted remotely using video/audio technology</li>\r\n            <li>There are limitations to telemedicine compared to in-person examinations</li>\r\n            <li>Technical difficulties may interrupt or prevent consultations</li>\r\n            <li>My provider may determine that telemedicine is not appropriate and require an in-person visit</li>\r\n            <li>Telemedicine sessions may be recorded for quality and training purposes</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>5. Sharing of Information</h2>\r\n        <p>I consent to the sharing of my health information with:</p>\r\n        <ul>\r\n            <li>Other healthcare providers involved in my care</li>\r\n            <li>Laboratory and diagnostic service providers</li>\r\n            <li>Insurance companies for claims processing (if applicable)</li>\r\n            <li>Emergency contacts in case of medical emergencies</li>\r\n        </ul>\r\n        <p>I understand that I may request restrictions on sharing certain information.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>6. Patient Responsibilities</h2>\r\n        <p>I agree to:</p>\r\n        <ul>\r\n            <li>Provide accurate and complete information about my health history</li>\r\n            <li>Inform my healthcare provider of any changes in my health condition</li>\r\n            <li>Follow the treatment plans and instructions provided</li>\r\n            <li>Attend scheduled appointments or cancel with adequate notice</li>\r\n            <li>Pay for services as per the payment terms</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>7. Acknowledgment of Rights</h2>\r\n        <p>I acknowledge that I have the right to:</p>\r\n        <ul>\r\n            <li>Access my medical records</li>\r\n            <li>Request corrections to my health information</li>\r\n            <li>Request restrictions on use or disclosure of my information</li>\r\n            <li>Receive a copy of the Privacy Policy</li>\r\n            <li>Revoke this consent at any time (with certain limitations)</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section class=\"declaration\">\r\n        <h2>Declaration</h2>\r\n        <p>By accepting this consent, I confirm that:</p>\r\n        <ul>\r\n            <li>I have read and understood this consent form</li>\r\n            <li>I have had the opportunity to ask questions</li>\r\n            <li>I voluntarily consent to the terms outlined above</li>\r\n            <li>I am authorized to provide this consent</li>\r\n        </ul>\r\n    </section>\r\n</div>\r\n','2025-12-28 22:58:35',NULL,'2025-12-28 22:58:35',NULL),(8,1,'staff-consent',1,'Terms and Conditions',NULL,'<div class=\"consent-document staff-consent\">\r\n    <p class=\"document-version\">Version 1.0 | Effective: December 2024</p>\r\n    \r\n    <section class=\"intro\">\r\n        <p>As a staff member using our healthcare platform, please read and accept the following terms and conditions. This agreement outlines your responsibilities and obligations when using the system.</p>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>1. Confidentiality Agreement</h2>\r\n        <p>I understand and agree that:</p>\r\n        <ul>\r\n            <li>All patient information is strictly confidential and protected by law</li>\r\n            <li>I will only access patient records necessary for my assigned duties</li>\r\n            <li>I will not share, copy, or disclose patient information to unauthorized persons</li>\r\n            <li>Confidentiality obligations continue even after I leave the organization</li>\r\n            <li>Breaching confidentiality may result in disciplinary action and legal consequences</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>2. Account Security</h2>\r\n        <p>I agree to:</p>\r\n        <ul>\r\n            <li>Keep my login credentials secure and not share them with anyone</li>\r\n            <li>Use strong passwords and change them regularly</li>\r\n            <li>Lock or log out of the system when away from my workstation</li>\r\n            <li>Report any suspected security breaches immediately</li>\r\n            <li>Not use another person\'s credentials to access the system</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>3. Appropriate Use of System</h2>\r\n        <p>I will use the healthcare platform only for:</p>\r\n        <ul>\r\n            <li>Legitimate healthcare-related activities within my scope of work</li>\r\n            <li>Accessing information I am authorized to view</li>\r\n            <li>Performing tasks assigned to me by my supervisors</li>\r\n        </ul>\r\n        <p>I will NOT:</p>\r\n        <ul>\r\n            <li>Access records out of curiosity or for personal reasons</li>\r\n            <li>Modify or delete records without proper authorization</li>\r\n            <li>Use the system for any illegal or unethical purposes</li>\r\n            <li>Install unauthorized software or bypass security measures</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>4. Data Entry Standards</h2>\r\n        <p>I agree to:</p>\r\n        <ul>\r\n            <li>Enter accurate and complete information into the system</li>\r\n            <li>Verify data before saving or submitting</li>\r\n            <li>Report any errors or discrepancies promptly</li>\r\n            <li>Follow established documentation standards and protocols</li>\r\n            <li>Not falsify or manipulate any records</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>5. Communication Guidelines</h2>\r\n        <p>When communicating with patients through the platform:</p>\r\n        <ul>\r\n            <li>Maintain professional and respectful communication</li>\r\n            <li>Respond to patient inquiries within established timeframes</li>\r\n            <li>Use only approved communication channels</li>\r\n            <li>Verify patient identity before sharing sensitive information</li>\r\n            <li>Follow protocols for escalating urgent matters</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>6. Compliance with Policies</h2>\r\n        <p>I agree to comply with:</p>\r\n        <ul>\r\n            <li>All organizational policies and procedures</li>\r\n            <li>Healthcare regulations and standards</li>\r\n            <li>Privacy laws and data protection requirements</li>\r\n            <li>Professional codes of conduct applicable to my role</li>\r\n            <li>Training requirements and certifications</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>7. Audit and Monitoring</h2>\r\n        <p>I understand and acknowledge that:</p>\r\n        <ul>\r\n            <li>All system activities are logged and monitored</li>\r\n            <li>Audits may be conducted to ensure compliance</li>\r\n            <li>Suspicious activities will be investigated</li>\r\n            <li>I may be asked to explain my access patterns if concerns arise</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>8. Reporting Obligations</h2>\r\n        <p>I agree to immediately report:</p>\r\n        <ul>\r\n            <li>Any suspected security breaches or data leaks</li>\r\n            <li>Unauthorized access attempts</li>\r\n            <li>Lost or stolen devices containing patient data</li>\r\n            <li>Any violations of policies by myself or others</li>\r\n            <li>System errors or malfunctions affecting patient care</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section>\r\n        <h2>9. Consequences of Violations</h2>\r\n        <p>I understand that violating these terms may result in:</p>\r\n        <ul>\r\n            <li>Suspension or termination of system access</li>\r\n            <li>Disciplinary action up to and including termination of employment</li>\r\n            <li>Civil or criminal liability</li>\r\n            <li>Professional licensing consequences</li>\r\n        </ul>\r\n    </section>\r\n    \r\n    <section class=\"declaration\">\r\n        <h2>Declaration</h2>\r\n        <p>By accepting this agreement, I confirm that:</p>\r\n        <ul>\r\n            <li>I have read and understood all the terms and conditions</li>\r\n            <li>I agree to comply with all obligations outlined above</li>\r\n            <li>I understand the consequences of non-compliance</li>\r\n            <li>I will complete any required training before accessing patient data</li>\r\n        </ul>\r\n    </section>\r\n</div>\r\n','2025-12-28 22:58:35',NULL,'2025-12-28 22:58:35',NULL);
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

-- Dump completed on 2025-12-29 12:12:21
