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
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (1,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(2,'facility',NULL,'fcty_address_line1','1','ADDRESS LINE 1','XYZ Place','1',NULL,NULL,NULL,NULL),(3,'facility',NULL,'fcty_address_landmark','1','LANDMARK','XYZ Landmark','1',NULL,NULL,NULL,NULL),(4,'facility',NULL,'fcty_city','1','CITY NAME','Banglore','1',NULL,NULL,NULL,NULL),(5,'facility',NULL,'fcty_state','1','STATE NAME','Karnata','1',NULL,NULL,NULL,NULL),(6,'facility',NULL,'fcty_pincode','1','000000','571101','1',NULL,NULL,NULL,NULL),(7,'facility',NULL,'fcty_country','1','COUNTRY NAME','India','1',NULL,NULL,NULL,NULL),(8,'facility',NULL,'fcty_contact_number','1','PHONE NUMBER','9876543210','1',NULL,NULL,NULL,NULL),(9,'facility',NULL,'fcty_email','1','EMAIL ADDRESS','16102000.raghu@gmail.com','1',NULL,NULL,NULL,NULL),(10,'facility',NULL,'fcty_website','1','WEBSITE URL',NULL,'1',NULL,NULL,NULL,NULL),(11,'facility',NULL,'fcty_teleconsultation_phone','1','PHONE NUMBER','6363703772','1',NULL,NULL,NULL,NULL),(12,'facility',NULL,'updated_by','1',NULL,'1','1',NULL,NULL,NULL,NULL),(13,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(14,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(15,'facility',NULL,'fcty_logo','1',NULL,'data/facility-logos/bd0754da10954108938323babc199d9a.png','1',NULL,NULL,NULL,NULL),(16,'facility',NULL,'updated_at','1','2025-12-16T22:01:28','2025-12-17T08:41:12.553294300','1',NULL,NULL,NULL,NULL),(17,'facility',NULL,'fcty_logo','1','data/facility-logos/bd0754da10954108938323babc199d9a.png',NULL,'1',NULL,NULL,NULL,NULL),(18,'facility',NULL,'updated_at','1','2025-12-17T08:41:13','2025-12-17T08:41:21.454789200','1',NULL,NULL,NULL,NULL),(19,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(20,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(21,'facility',NULL,'fcty_type','1','Hospital','hospital','1',NULL,NULL,NULL,NULL),(22,'facility',NULL,'fcty_logo','1',NULL,'data/facility-logos/484a91ca5a1345febd1791d66854e318.png','1',NULL,NULL,NULL,NULL),(23,'facility',NULL,'updated_at','1','2025-12-17T09:04:49','2025-12-17T09:08:32.612472','1',NULL,NULL,NULL,NULL),(24,'patient',NULL,'pati_profile_picture_url','1202512161',NULL,'data/patient-profile-pictures/733f81fafeb84254b958ece59f111b16.png','1',NULL,NULL,NULL,NULL),(25,'patient',NULL,'updated_at','1202512161','2025-12-16T19:25:43','2025-12-17T09:12:45.560872700','1',NULL,NULL,NULL,NULL),(26,'patient',NULL,'pati_email','1202512161','16102000.raghu@gmail.com','16102000.raghu2@gmail.com','1',NULL,NULL,NULL,NULL),(27,'patient',NULL,'pati_phone_primary','1202512161','9876543210','6363703772','2',NULL,NULL,NULL,NULL),(28,'patient',NULL,'updated_by','1202512161','1','2','2',NULL,NULL,NULL,NULL),(29,'doctor_details',NULL,'ddet_speciality','2','General Physician','sdfsdf','2',NULL,NULL,NULL,NULL),(30,'doctor_details',NULL,'ddet_qualification','2','MBBS','sd','2',NULL,NULL,NULL,NULL),(31,'doctor_details',NULL,'ddet_medical_registration_no','2','9876543210','dffsdf','2',NULL,NULL,NULL,NULL),(32,'doctor_details',NULL,'ddet_career_start_date','2','2025-12-15','2025-12-01','2',NULL,NULL,NULL,NULL),(33,'doctor_details',NULL,'updated_by','2','1','2','2',NULL,NULL,NULL,NULL),(34,'doctor_details',NULL,'ddet_speciality','2','sdfsdf','General Physician','2',NULL,NULL,NULL,NULL),(35,'doctor_details',NULL,'ddet_qualification','2','sd','MMBS','2',NULL,NULL,NULL,NULL),(36,'doctor_details',NULL,'ddet_medical_registration_no','2','dffsdf','123456','2',NULL,NULL,NULL,NULL),(37,'doctor_details',NULL,'ddet_career_start_date','2','2025-12-01','2025-11-30','2',NULL,NULL,NULL,NULL),(38,'facility_staff',NULL,'fstf_mobile_no','1','PHONE NUMBER','6363703772','1',NULL,NULL,NULL,NULL),(39,'facility_staff',NULL,'fstf_show_profile_picture','1','false','true','1',NULL,NULL,NULL,NULL),(40,'facility_staff',NULL,'updated_by','1',NULL,'1','1',NULL,NULL,NULL,NULL),(41,'doctor_details',NULL,'ddet_career_start_date','2','2025-11-30','2025-08-31','2',NULL,NULL,NULL,NULL),(42,'doctor_details',NULL,'ddet_career_start_date','2','2025-08-31','2025-02-28','2',NULL,NULL,NULL,NULL),(43,'doctor_details',NULL,'ddet_doctor_profile_completed','2',NULL,'true','2',NULL,NULL,NULL,NULL),(44,'doctor_details',NULL,'ddet_doctor_profile_completed','2','false','true','2',NULL,NULL,NULL,NULL);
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
  `ddet_doctor_profile_setup_skipped_at` datetime DEFAULT NULL,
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
INSERT INTO `doctor_details` VALUES (NULL,NULL,2,'General Physician','MMBS','123456','data/staff-reg-certificates/96d5cc93cce842c1ba0fcd61e04c5ebc.jpg','2025-02-28','2025-12-16',0,'data/staff-digital-signatures/d48443e357c74a6f995f80563d0509b7.png',1,NULL,NULL,NULL,NULL,1,'2025-12-16 19:24:19',2,'2026-01-02 13:01:11',NULL),(NULL,NULL,5,NULL,NULL,NULL,'data/staff-reg-certificates/0dc04e510b0b49ba8cf9db045053bfe8.jpg',NULL,'2026-01-01',NULL,'data/staff-digital-signatures/26676dc8e63f44b0b1b8365e6a1c7504.png',0,NULL,NULL,NULL,NULL,3,'2026-01-01 19:36:38',3,'2026-01-02 15:15:07',NULL);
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
  `fstf_email_verification_skipped_at` datetime DEFAULT NULL,
  `fstf_is_mobile_verified` tinyint(1) DEFAULT NULL,
  `fstf_mobile_verified_at` datetime DEFAULT NULL,
  `fstf_mobile_verification_skipped_at` datetime DEFAULT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facility_staff`
--

LOCK TABLES `facility_staff` WRITE;
/*!40000 ALTER TABLE `facility_staff` DISABLE KEYS */;
INSERT INTO `facility_staff` VALUES (1,1,1,'System','Administrator','admin','admin@gmail.com','6363703772','MALE','$2a$10$WOTd9F/AjhHfiFaiYyHfmu3vbQBZz/jMrkKjinMDxA6/0IjXkI55G',1,NULL,1,1,0,'2026-01-01 13:27:00',NULL,0,NULL,NULL,1,'2026-01-02 13:00:01',1,0,1,NULL,NULL,NULL,'2025-12-16 19:23:05',1,'2026-01-02 13:00:08'),(2,1,1,'Dr Raghavendra','K J','dr_raghavendra_kj','16102000.raghu@gmail.com','9876543210','MALE','$2a$10$4AYe4FxafB.UuPpE30PziOMXbAZV4Dt8AFxOZtC96EdrnWlTp5HfK',1,'data/staff-profile-pictures/a7b765f7cc17415b840ce622af3134a7.png',1,2,1,'2026-01-02 13:01:06',NULL,0,'2025-12-26 10:35:17',NULL,1,'2026-01-01 19:16:50',1,1,1,NULL,NULL,1,'2025-12-16 19:24:19',1,'2026-01-02 13:01:06'),(3,1,1,'Dr Yashwanth',NULL,'dr_yashwanth','raghava.indra.kj@bluecrimson.in','9876543211','MALE','$2a$10$0Ss078mRilTyAFkvwIpgFelFSeFqjlPdFBfKRLx/sYSAhnXjEIH.S',1,NULL,1,1,1,'2026-01-01 19:23:44',NULL,0,NULL,NULL,1,'2026-01-01 19:23:13',0,0,1,NULL,NULL,1,'2025-12-17 12:44:25',1,'2026-01-01 19:23:44'),(4,1,1,'Dr','Suma','dr_suma','dr.suma@gmail.com','9879879877','MALE','$2a$10$xFq9Cs7.EoOlnQ2nY8uLauhdNkEG2cqfb.0KQumdDdtIQoYws.GIG',1,NULL,1,1,NULL,NULL,NULL,NULL,NULL,NULL,1,'2025-12-31 00:11:33',0,0,1,NULL,NULL,1,'2025-12-17 12:46:53',1,'2025-12-31 00:12:09'),(5,1,1,'Rachan','K J','rachana_kj','raghavendra.kj@bluecrimson.in','6363703778','FEMALE','$2a$10$F2J1mhJxIWvebJYzo4EWgeGYcSihJ.6DnlTNILaGwEFmIJYUD9QNS',0,NULL,1,2,0,'2026-01-02 15:12:05',NULL,0,NULL,NULL,NULL,'2026-01-02 15:15:19',0,0,1,NULL,NULL,3,'2026-01-01 19:36:38',3,'2026-01-02 18:33:06');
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
) ENGINE=InnoDB AUTO_INCREMENT=150 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_session`
--

LOCK TABLES `login_session` WRITE;
/*!40000 ALTER TABLE `login_session` DISABLE KEYS */;
INSERT INTO `login_session` VALUES (1,'STAFF',1,NULL,'admin@gmail.com','6acbb6c87bf443169b4d96c17a87f37c','2025-12-16 19:23:26','2025-12-17 07:23:26','2025-12-16 20:02:46','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(2,'STAFF',1,NULL,'admin@gmail.com','70ae67b7652b4747a708d9d3d47bdb4c','2025-12-16 20:02:46','2025-12-17 08:02:46','2025-12-16 20:04:30','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(3,'STAFF',1,NULL,'admin@gmail.com','205798f76d7f43d8a47f85ee6ddcd680','2025-12-16 20:04:30','2025-12-17 08:04:30','2025-12-16 20:09:23','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(4,'STAFF',1,NULL,'admin@gmail.com','a2f264e9c304494984ba6101cd2a4a4e','2025-12-16 20:09:23','2025-12-17 08:09:23','2025-12-16 20:09:23','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(5,'STAFF',1,NULL,'admin@gmail.com','605acf5b66f147ba8849e4d3b612dea3','2025-12-16 20:09:23','2025-12-17 08:09:23','2025-12-16 20:18:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(6,'STAFF',1,NULL,'admin@gmail.com','ae0854281d9c4315a5f9726a48b88007','2025-12-16 20:18:02','2025-12-17 08:18:02','2025-12-16 20:28:24','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(7,'STAFF',1,NULL,'admin@gmail.com','44ac33f80206459ea246d750e280915c','2025-12-16 20:28:24','2025-12-17 08:28:24','2025-12-16 21:45:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(8,'STAFF',1,NULL,'admin@gmail.com','43512932a9834724aa55093ceabee588','2025-12-16 21:45:03','2025-12-17 09:45:03','2025-12-16 21:49:09','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(9,'STAFF',1,NULL,'admin@gmail.com','2b393585c9bd4157ad1e7dbdab9f1981','2025-12-16 21:49:09','2025-12-17 09:49:09','2025-12-16 21:52:02','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(10,'STAFF',1,NULL,'admin@gmail.com','5a46d488c4d74ee1be512b63e56738c1','2025-12-16 21:52:02','2025-12-17 09:52:02','2025-12-16 22:27:57','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(11,'STAFF',1,NULL,'admin@gmail.com','8e883f56f2ac42c0bfc442fea076b4ce','2025-12-16 22:27:57','2025-12-17 10:27:57','2025-12-17 08:37:50','10.41.67.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(12,'STAFF',1,NULL,'admin@gmail.com','220ac74d857845c38375936362c44b1c','2025-12-17 08:37:50','2025-12-17 20:37:50','2025-12-17 12:43:26','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(13,'PATIENT',NULL,1202512161,'16102000.raghu@gmail.com','50e4cf3eb8bc4dac8df7687febedf4cf','2025-12-17 09:17:07','2025-12-18 09:17:07',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(14,'PATIENT',NULL,1202512161,'16102000.raghu@gmail.com','e1854161ca3341adbdd6e7e3937f7e2a','2025-12-17 09:32:39','2025-12-18 09:32:39',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(15,'STAFF',1,NULL,'admin@gmail.com','7cfbb046946444e280359d49406630f2','2025-12-17 12:43:26','2025-12-18 00:43:26','2025-12-18 10:42:26','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(16,'STAFF',1,NULL,'admin@gmail.com','dbcae4faf7ec4928978e0daab9a7d74b','2025-12-18 10:42:26','2025-12-18 22:42:26','2025-12-19 18:05:56','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(17,'STAFF',1,NULL,'admin@gmail.com','e5bea496239a46b98ef4903621b14ad3','2025-12-19 18:05:56','2025-12-20 06:05:56','2025-12-20 11:31:31','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(18,'STAFF',1,NULL,'admin@gmail.com','25a5daa0735a4e7d91b7e62c7364db6d','2025-12-20 11:31:31','2025-12-20 23:31:31','2025-12-21 18:46:52','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(19,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','8008c6fcf3c04b878be0b5b9f0cc123d','2025-12-20 18:49:45','2025-12-21 18:49:45',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(20,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','8d364958a4ef4e398ab754d43ef1b29d','2025-12-20 19:08:51','2025-12-21 19:08:51',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(21,'STAFF',2,NULL,'16102000.raghu@gmail.com','92177798492d4366b86d7b3ea29ef31a','2025-12-20 19:16:42','2025-12-21 07:16:42','2025-12-20 19:17:13','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(22,'STAFF',2,NULL,'16102000.raghu@gmail.com','6a950cfed37c41eb801792169de5dd66','2025-12-20 19:17:13','2025-12-21 07:17:13','2025-12-20 19:36:00','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(23,'STAFF',2,NULL,'16102000.raghu@gmail.com','b5c7826f679d42fa83843174eeb5c30e','2025-12-20 19:36:01','2025-12-21 07:36:01','2025-12-20 19:36:14','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(24,'STAFF',2,NULL,'16102000.raghu@gmail.com','c54cc063dd344d28b2b5bd5bde1ace7f','2025-12-20 19:36:14','2025-12-21 07:36:14','2025-12-20 20:25:07','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(25,'STAFF',2,NULL,'16102000.raghu@gmail.com','3f6232dda386415db0e292b9f44c73b7','2025-12-20 20:25:07','2025-12-21 08:25:07','2025-12-20 20:26:10','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(26,'STAFF',2,NULL,'16102000.raghu@gmail.com','f7333322e52d4c5183bf194bae9fa93f','2025-12-20 20:26:10','2025-12-21 08:26:10','2025-12-20 21:27:02','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(27,'STAFF',2,NULL,'16102000.raghu@gmail.com','9eab5cb688fd4797825f8735e5aa876c','2025-12-20 21:27:02','2025-12-21 09:27:02','2025-12-20 22:27:41','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(28,'STAFF',2,NULL,'16102000.raghu@gmail.com','d6f72e9b85794999a0ebb422afc0c2ab','2025-12-20 22:27:41','2025-12-21 10:27:41','2025-12-20 22:31:38','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(29,'STAFF',2,NULL,'16102000.raghu@gmail.com','6636287003ef4d8c8fd0b212899ebd26','2025-12-20 22:31:38','2025-12-21 10:31:38','2025-12-20 22:33:16','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(30,'STAFF',2,NULL,'16102000.raghu@gmail.com','9f12ef5c62034e6d9ec2f149bdd6eb48','2025-12-20 22:33:16','2025-12-21 10:33:16','2025-12-20 22:34:31','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(31,'STAFF',2,NULL,'16102000.raghu@gmail.com','ae203b1d626847f38eacf3aee8a8f59f','2025-12-20 22:34:31','2025-12-21 10:34:31','2025-12-20 23:05:21','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(32,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','4050499644fe49658958ab5fc8dd73c9','2025-12-20 22:58:07','2025-12-21 22:58:07',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(33,'STAFF',2,NULL,'16102000.raghu@gmail.com','84667582e9d846249f4f64c3986fd3e1','2025-12-20 23:05:21','2025-12-21 11:05:21','2025-12-21 00:00:20','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(34,'STAFF',2,NULL,'16102000.raghu@gmail.com','d52d752498a543e5bbf1e11d7f3a86d1','2025-12-21 00:00:20','2025-12-21 12:00:20','2025-12-21 02:00:40','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(35,'STAFF',2,NULL,'16102000.raghu@gmail.com','3e5277b53d53417d85dc381194fcdef1','2025-12-21 02:00:40','2025-12-21 14:00:40','2025-12-21 02:06:44','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(36,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','ecce4e370a3d47e0954a4c85fa0c9f99','2025-12-21 02:04:23','2025-12-22 02:04:23',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(37,'STAFF',2,NULL,'16102000.raghu@gmail.com','daa029ce47ad47daacaa11834f9260ef','2025-12-21 02:06:44','2025-12-21 14:06:44','2025-12-21 02:35:57','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(38,'STAFF',2,NULL,'16102000.raghu@gmail.com','63639d8e902c4fc196859072e8977ad2','2025-12-21 02:35:57','2025-12-21 14:35:57','2025-12-21 14:13:51','172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(39,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','4381f60db1394c8fb03cb0c9e9da78c4','2025-12-21 02:41:06','2025-12-22 02:41:06',NULL,'172.25.216.85','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(40,'PATIENT',NULL,1202512202,'16102000.raghu@gmail.com','6ccef62cf3c448a5b1186fb13da2bf5c','2025-12-21 02:41:31','2025-12-22 02:41:31',NULL,'172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(41,'STAFF',2,NULL,'16102000.raghu@gmail.com','93374e8d907f4fab9f16b0535f18f409','2025-12-21 14:13:51','2025-12-22 02:13:51','2025-12-21 14:14:11','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(42,'STAFF',2,NULL,'16102000.raghu@gmail.com','076cdcf21bbb4b549507862e1bed8476','2025-12-21 14:14:11','2025-12-22 02:14:11','2025-12-21 18:23:12','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(43,'STAFF',2,NULL,'16102000.raghu@gmail.com','713579b46f5b48daa049266fadade497','2025-12-21 18:23:12','2025-12-22 06:23:12','2025-12-22 08:47:24','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(44,'STAFF',1,NULL,'admin@gmail.com','c19379f16032405daba3be07534e8b5f','2025-12-21 18:46:52','2025-12-22 06:46:52','2025-12-24 13:23:10','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(45,'STAFF',2,NULL,'16102000.raghu@gmail.com','8f5a7687622b4fd892af4feace1e0a2c','2025-12-22 08:47:24','2025-12-22 20:47:24','2025-12-22 08:49:42','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(46,'STAFF',2,NULL,'16102000.raghu@gmail.com','bf42b0650dcf421abaad94fda5ad2424','2025-12-22 08:49:42','2025-12-22 20:49:42','2025-12-22 08:55:18','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(47,'STAFF',2,NULL,'16102000.raghu@gmail.com','c4b6dbd0b9a34edb82a370a407786531','2025-12-22 08:55:18','2025-12-22 20:55:18','2025-12-22 09:11:37','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(48,'STAFF',2,NULL,'16102000.raghu@gmail.com','7952e15d93da494da809257d5a526eeb','2025-12-22 09:11:37','2025-12-22 21:11:37','2025-12-22 09:57:05','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(49,'STAFF',2,NULL,'16102000.raghu@gmail.com','ec3fdd486f6f4fc49ba65c1b5bd93288','2025-12-22 09:57:06','2025-12-22 21:57:06','2025-12-25 11:57:30','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(50,'STAFF',1,NULL,'admin@gmail.com','3b58da21f2c84d8688108b8e705cfc4a','2025-12-24 13:23:11','2025-12-25 01:23:11','2025-12-28 13:42:32','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(51,'STAFF',2,NULL,'16102000.raghu@gmail.com','1bd4d6923b204e5c9feb3b03302fc2cb','2025-12-25 11:57:30','2025-12-25 23:57:30','2025-12-25 12:12:45','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(52,'STAFF',2,NULL,'16102000.raghu@gmail.com','55a44d2cf61b42c7a4db20d255667ba4','2025-12-25 12:12:45','2025-12-26 00:12:45','2025-12-25 12:27:34','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(53,'STAFF',2,NULL,'16102000.raghu@gmail.com','824982f622a04040a93654397f7740d2','2025-12-25 12:27:34','2025-12-26 00:27:34','2025-12-25 13:31:07','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(54,'STAFF',2,NULL,'16102000.raghu@gmail.com','4ff6ef79916c425aaa6c6cb8ac914cfa','2025-12-25 13:31:08','2025-12-26 01:31:08','2025-12-25 15:17:45','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(55,'STAFF',2,NULL,'16102000.raghu@gmail.com','814faa2fc1864144ad0e59fa1e04dd45','2025-12-25 15:17:45','2025-12-26 03:17:45','2025-12-25 17:59:35','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(56,'STAFF',2,NULL,'16102000.raghu@gmail.com','09e401f99f6d4355a37acb71f72a49be','2025-12-25 17:59:36','2025-12-26 05:59:36','2025-12-25 19:58:36','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(57,'STAFF',2,NULL,'16102000.raghu@gmail.com','47f7da9aeff54249b4389806356b5296','2025-12-25 19:58:37','2025-12-26 07:58:37','2025-12-26 09:31:53','172.25.216.85','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(58,'STAFF',2,NULL,'16102000.raghu@gmail.com','f351e614e5784fe2b0f6a5a0a98c57d6','2025-12-26 09:31:53','2025-12-26 21:31:53','2025-12-26 09:45:18','127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(59,'STAFF',2,NULL,'16102000.raghu@gmail.com','0da7b56434cf4f29bf1840a27480bd7b','2025-12-26 09:45:18','2025-12-26 21:45:18','2025-12-26 10:34:36','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(60,'STAFF',2,NULL,'16102000.raghu@gmail.com','b4d515aca5b04fb4a85bee9b6b58790e','2025-12-26 10:34:36','2025-12-26 22:34:36','2025-12-26 11:13:28','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(61,'STAFF',2,NULL,'16102000.raghu@gmail.com','f7330ffb55324d2d9823a083a816cb5c','2025-12-26 11:13:28','2025-12-26 23:13:28','2025-12-27 10:54:01','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(62,'STAFF',2,NULL,'16102000.raghu@gmail.com','398aeec28cde42a1aa47dc4c00385d46','2025-12-27 10:54:02','2025-12-27 22:54:02','2025-12-27 11:51:10','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(63,'STAFF',2,NULL,'16102000.raghu@gmail.com','8ec25d3b5ddd4e7db43f1a92b6469aa2','2025-12-27 11:51:10','2025-12-27 23:51:10','2025-12-28 00:15:20','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(64,'STAFF',2,NULL,'16102000.raghu@gmail.com','c58723a26bb1468fb8264b00dffb3334','2025-12-28 00:15:20','2025-12-28 12:15:20','2025-12-28 12:09:56','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(65,'STAFF',2,NULL,'16102000.raghu@gmail.com','acc8318928624f7bac3eaa2082b600c3','2025-12-28 12:09:56','2025-12-29 00:09:56','2025-12-28 13:41:44','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(66,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','18768cbcf8e1448fa46129ebbc462941','2025-12-28 13:07:28','2025-12-29 13:07:28',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(67,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a06fa323c89c4fde8e991d094ac72adf','2025-12-28 13:07:37','2025-12-29 13:07:37',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(68,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','02e33577d69e4db7ad6efdfe5c1f3519','2025-12-28 13:22:39','2025-12-29 13:22:39',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(69,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','0ab641676bdf45d98f50846a368c73b6','2025-12-28 13:22:47','2025-12-29 13:22:47',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(70,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','336bf280aa3240e8b7805cebe7723c4d','2025-12-28 13:23:34','2025-12-29 13:23:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(71,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','c74b485fb9a44e498a4c918aefb70dcc','2025-12-28 13:31:24','2025-12-29 13:31:24',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(72,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','c937c4bb185745fca576b460ceb18fc6','2025-12-28 13:31:24','2025-12-29 13:31:24',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(73,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','5eae5f648df549b7b023c525926784dd','2025-12-28 13:31:27','2025-12-29 13:31:27',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(74,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','fada387468ac4acbb5c4492be1ff389d','2025-12-28 13:31:29','2025-12-29 13:31:29',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(75,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e6ef82cd277f4c26a6b40c8228e12e2f','2025-12-28 13:31:34','2025-12-29 13:31:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(76,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e1d47035399847879b049bf693d96beb','2025-12-28 13:31:40','2025-12-29 13:31:40',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(77,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','14f933e3e12c49a2bea8c46c5be904f4','2025-12-28 13:31:54','2025-12-29 13:31:54',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(78,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','bf610d7a656746dabf8e83b18e567d85','2025-12-28 13:32:01','2025-12-29 13:32:01',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(79,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e776ac6b7e8b43239363123bb7b3a197','2025-12-28 13:32:28','2025-12-29 13:32:28',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(80,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','6e95a8771f4f4f24a7934b22d24e9abc','2025-12-28 13:32:29','2025-12-29 13:32:29',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(81,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','79c1c821e3b94a20b7d0ae4648f87cce','2025-12-28 13:32:32','2025-12-29 13:32:32',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(82,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','8f7540baefeb4c6ebdc4a0e3d6379789','2025-12-28 13:32:35','2025-12-29 13:32:35',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(83,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','008095f2abf54530b7c369322c37f744','2025-12-28 13:33:34','2025-12-29 13:33:34',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(84,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','3fe2429fdc69406cbd3de926a9f9a25c','2025-12-28 13:33:56','2025-12-29 13:33:56',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(85,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','e486700a7c1847a7b0f74b7ef0d009de','2025-12-28 13:39:21','2025-12-29 13:39:21',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(86,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','80468db2b6aa46888b60f8884ba50946','2025-12-28 13:39:21','2025-12-29 13:39:21',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(87,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a6d1e6e0bd69478bb24c530764b6138a','2025-12-28 13:39:41','2025-12-29 13:39:41',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(88,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','a90373a195224b0c9660d8dcc55bf138','2025-12-28 13:40:03','2025-12-29 13:40:03',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(89,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','1ab5bfa67a8d43c7a51bf6adc9b3766f','2025-12-28 13:40:39','2025-12-29 13:40:39',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(90,'PATIENT',NULL,1202512281,'16102000.raghu@gmail.com','2709eacd8b594636ade2d6fa6c88e663','2025-12-28 13:40:53','2025-12-29 13:40:53',NULL,'127.0.0.1','Mozilla/5.0 (Linux; Android 8.0.0; SM-G955U Build/R16NW) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Mobile Safari/537.36',1,NULL),(91,'STAFF',2,NULL,'16102000.raghu@gmail.com','4b40beda6912413bae9cb522db8841ad','2025-12-28 13:41:44','2025-12-29 01:41:44','2025-12-29 02:56:33','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(92,'STAFF',1,NULL,'admin@gmail.com','34ef977b972b4d0c8727655383f44707','2025-12-28 13:42:32','2025-12-29 01:42:32','2025-12-28 15:13:18','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(93,'STAFF',1,NULL,'admin@gmail.com','5fd509815b91426bb89a58139cb921e4','2025-12-28 15:13:18','2025-12-29 03:13:18','2025-12-28 19:47:25','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(96,'STAFF',1,NULL,'admin@gmail.com','014743b173bc437e9c2ebacb9a12449c','2025-12-28 19:47:25','2025-12-29 07:47:25','2025-12-28 19:59:49','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(97,'STAFF',1,NULL,'admin@gmail.com','91ecd5a1150f4b2d8c27b5abae9f395c','2025-12-28 19:59:49','2025-12-29 07:59:49','2025-12-29 09:14:38','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(98,'STAFF',2,NULL,'16102000.raghu2@gmail.com','0dc2acb18eb34fd98a3efb42fc115bda','2025-12-29 02:56:33','2025-12-29 14:56:33','2025-12-31 00:15:52','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(99,'STAFF',1,NULL,'admin@gmail.com','db125a452ce94bb2b79ec3e8a20ac597','2025-12-29 09:14:38','2025-12-29 21:14:38','2025-12-29 09:20:46','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(100,'STAFF',1,NULL,'admin@gmail.com','76c178173bb84200b7eeb535f41d71e4','2025-12-29 09:20:46','2025-12-29 21:20:46','2025-12-29 09:24:24','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(101,'STAFF',1,NULL,'admin@gmail.com','a22d57e101f4422ca10207d2dd50e62f','2025-12-29 09:24:24','2025-12-29 21:24:24','2025-12-29 11:51:52','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(102,'STAFF',1,NULL,'admin@gmail.com','1dddbea2a15548b692fde4ef5a6877da','2025-12-29 11:51:52','2025-12-29 23:51:52','2025-12-29 11:57:54','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(103,'STAFF',1,NULL,'admin@gmail.com','778a6a50942a4c7e886c7d8157daafbd','2025-12-29 11:57:54','2025-12-29 23:57:54','2025-12-29 15:15:43','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(104,'STAFF',1,NULL,'admin@gmail.com','ef8e3c40a3464bccbf73b8c0586087f3','2025-12-29 15:15:43','2025-12-30 03:15:43','2025-12-29 16:16:41','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(105,'STAFF',1,NULL,'admin@gmail.com','0b59c88404d5436eb30137e136966261','2025-12-29 16:16:41','2025-12-30 04:16:41','2025-12-29 16:24:03','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(106,'STAFF',1,NULL,'admin@gmail.com','a60a4576933a4e7ca569607141139147','2025-12-29 16:24:03','2025-12-30 04:24:03','2025-12-29 16:49:11','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(107,'STAFF',1,NULL,'admin@gmail.com','92a32e136109406bb325969b3b13e9e5','2025-12-29 16:49:11','2025-12-30 04:49:11','2025-12-29 22:09:55','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(108,'STAFF',1,NULL,'admin@gmail.com','85e4d5eb696c4188b246ec9a5517bcdc','2025-12-29 22:09:55','2025-12-30 10:09:55','2025-12-30 12:02:02','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(109,'STAFF',1,NULL,'admin@gmail.com','a62effb541924f069463c8375bc33354','2025-12-30 12:02:02','2025-12-31 00:02:02','2025-12-30 21:14:08','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(110,'STAFF',1,NULL,'admin@gmail.com','857148b15e4f425e8c8ca99fc4713e3d','2025-12-30 21:14:09','2025-12-31 09:14:09','2025-12-30 23:16:55','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(111,'STAFF',1,NULL,'admin@gmail.com','552dbb929de44c8987534e5b4ad1a799','2025-12-30 23:16:55','2025-12-31 11:16:55','2025-12-30 23:17:57','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(112,'STAFF',1,NULL,'admin@gmail.com','09f796cb9ae14aaab069a830529dcdc2','2025-12-30 23:17:57','2025-12-31 11:17:57','2025-12-31 00:02:00','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(113,'STAFF',1,NULL,'admin@gmail.com','cbd6d2b5a92849b29e7baa9d1248ff18','2025-12-31 00:02:00','2025-12-31 12:02:00','2025-12-31 00:10:39','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(114,'STAFF',1,NULL,'admin@gmail.com','be89d019604a47b6b07054efb0627512','2025-12-31 00:10:39','2025-12-31 12:10:39','2025-12-31 00:13:35','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(115,'STAFF',4,NULL,'dr.suma@gmail.com','e18997d7aefe4775a8910fc04c66cc24','2025-12-31 00:11:14','2025-12-31 12:11:14',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(116,'STAFF',1,NULL,'admin@gmail.com','c845d1d5872248c89eafea789ff5692a','2025-12-31 00:13:35','2025-12-31 12:13:35','2025-12-31 12:02:02','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(119,'STAFF',2,NULL,'16102000.raghu2@gmail.com','782415e0ef734745b53213c79051f7ff','2025-12-31 00:15:52','2025-12-31 12:15:52','2025-12-31 09:41:11','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(120,'STAFF',2,NULL,'16102000.raghu@gmail.com','77c2838d4f164661afe26c839f4063ab','2025-12-31 09:41:11','2025-12-31 21:41:11','2025-12-31 17:59:27','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(121,'STAFF',1,NULL,'admin@gmail.com','fff304f709a449bd8aff03d61a2b7ac8','2025-12-31 12:02:03','2026-01-01 00:02:03','2025-12-31 12:28:52','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(122,'STAFF',1,NULL,'admin@gmail.com','0a086fdfee8941f89768141fbe184bb7','2025-12-31 12:28:52','2026-01-01 00:28:52','2026-01-01 05:44:54','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(123,'STAFF',2,NULL,'16102000.raghu@gmail.com','fa420c55b3d042fa89b438aa01135085','2025-12-31 17:59:27','2026-01-01 05:59:27','2026-01-01 12:12:40','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(124,'STAFF',1,NULL,'admin@gmail.com','b6e0d27b7b53457dba6640afa7b69a78','2026-01-01 05:44:54','2026-01-01 17:44:54','2026-01-01 18:15:55','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0',0,'LOGGED_IN_ELSEWHERE'),(125,'STAFF',2,NULL,'16102000.raghu@gmail.com','8787a804275f432b98806349f8fe6a7d','2026-01-01 12:12:41','2026-01-02 00:12:41','2026-01-01 13:32:21','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0',0,'LOGGED_IN_ELSEWHERE'),(126,'STAFF',2,NULL,'16102000.raghu@gmail.com','b52b48bd75784b22a2b87e3cbd29f7eb','2026-01-01 13:32:21','2026-01-02 01:32:21','2026-01-01 14:35:53','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0',0,'LOGGED_IN_ELSEWHERE'),(127,'STAFF',2,NULL,'16102000.raghu@gmail.com','34100c10da984f36b38d642a87f7b32d','2026-01-01 14:35:53','2026-01-02 02:35:53','2026-01-01 18:16:25','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(128,'STAFF',1,NULL,'admin@gmail.com','de6e3392c4ae4da083bc6e98ebf429b7','2026-01-01 18:15:56','2026-01-02 06:15:56','2026-01-02 12:59:58','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(129,'STAFF',2,NULL,'16102000.raghu@gmail.com','2b975dea3eb84e13ab534f137506b775','2026-01-01 18:16:25','2026-01-02 06:16:25','2026-01-01 18:46:00','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(130,'STAFF',2,NULL,'16102000.raghu@gmail.com','ef2bc4f700c440e6b48dc00d1d744a86','2026-01-01 18:46:00','2026-01-02 06:46:00','2026-01-01 18:49:00','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(131,'STAFF',2,NULL,'16102000.raghu@gmail.com','27a6873531714c61b37863596d800fd9','2026-01-01 18:49:00','2026-01-02 06:49:00','2026-01-01 18:50:25','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(132,'STAFF',2,NULL,'16102000.raghu@gmail.com','3190a9b64110458d92470c936c03909e','2026-01-01 18:50:25','2026-01-02 06:50:25','2026-01-01 18:52:27','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(133,'STAFF',2,NULL,'16102000.raghu@gmail.com','9f3becc280104a5b93b13df3408204bc','2026-01-01 18:52:27','2026-01-02 06:52:27','2026-01-01 18:53:22','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(134,'STAFF',2,NULL,'16102000.raghu@gmail.com','f32d316e630147469f536c6b7fb680be','2026-01-01 18:53:22','2026-01-02 06:53:22','2026-01-01 19:00:06','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(135,'STAFF',2,NULL,'16102000.raghu@gmail.com','5cbbee1cc09c492b8c377d93f25b054c','2026-01-01 19:00:06','2026-01-02 07:00:06','2026-01-01 19:02:14','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(136,'STAFF',2,NULL,'16102000.raghu@gmail.com','385bbbf2c90248d3a41b908a171a73d4','2026-01-01 19:02:14','2026-01-02 07:02:14','2026-01-01 19:14:23','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(137,'STAFF',2,NULL,'16102000.raghu@gmail.com','adf65d3ce1bc4cc596d63e3bce4cfef6','2026-01-01 19:14:23','2026-01-02 07:14:23','2026-01-01 19:15:24','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(138,'STAFF',2,NULL,'16102000.raghu@gmail.com','4a3b73e941aa4537a18fc7858350dd6f','2026-01-01 19:15:24','2026-01-02 07:15:24','2026-01-01 19:16:35','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(139,'STAFF',2,NULL,'16102000.raghu@gmail.com','5e499d8a5cdf43358585312850132c45','2026-01-01 19:16:35','2026-01-02 07:16:35','2026-01-02 13:00:31','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(140,'STAFF',3,NULL,'raghava.indra.kj@bluecrimson.in','c9a932507aa94bb6b4242de7847fa579','2026-01-01 19:18:01','2026-01-02 07:18:01',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(141,'STAFF',5,NULL,'raghavendra.kj@bluecrimson.in','2bfd59a3770c4b0abde0759e54165e3f','2026-01-01 19:36:55','2026-01-02 07:36:55','2026-01-01 19:47:09','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(142,'STAFF',5,NULL,'raghavendra.kj@bluecrimson.in','107bd1f565ec4aedad520cfff5cb4be9','2026-01-01 19:47:09','2026-01-02 07:47:09','2026-01-02 08:26:18','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(143,'STAFF',5,NULL,'raghavendra.kj@bluecrimson.in','8078ca0677f84b04a2ef9c016bfb4017','2026-01-02 08:26:18','2026-01-02 20:26:18','2026-01-02 08:52:12','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(144,'STAFF',5,NULL,'raghavendra.kj@bluecrimson.in','cb241c4bfdf84de39d1479d70a1031b3','2026-01-02 08:52:12','2026-01-02 20:52:12','2026-01-02 13:20:18','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(145,'STAFF',1,NULL,'admin@gmail.com','d7a3a242a8164c86959e58772d52d628','2026-01-02 12:59:58','2026-01-03 00:59:58',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(146,'STAFF',2,NULL,'16102000.raghu@gmail.com','ee3a8841a80148df84fbc189e3b94280','2026-01-02 13:00:31','2026-01-03 01:00:31','2026-01-02 13:03:07','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(147,'STAFF',2,NULL,'16102000.raghu@gmail.com','f962be77a3824927826eca51f5677864','2026-01-02 13:03:07','2026-01-03 01:03:07','2026-01-02 18:55:28','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',0,'LOGGED_IN_ELSEWHERE'),(148,'STAFF',5,NULL,'raghavendra.kj@bluecrimson.in','549a2ef322744d2da59198c3dbe943f5','2026-01-02 13:20:18','2026-01-03 01:20:18',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL),(149,'STAFF',2,NULL,'16102000.raghu@gmail.com','b33aed9d84ba4098914f22808d73cd78','2026-01-02 18:55:28','2026-01-03 06:55:28',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36',1,NULL);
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
  `pati_phone_verification_skipped_at` datetime DEFAULT NULL,
  `pati_phone_verified_at` datetime DEFAULT NULL,
  `pati_phone_secondary` varchar(15) DEFAULT NULL,
  `pati_whatsapp_no` varchar(15) DEFAULT NULL,
  `pati_email` varchar(40) DEFAULT NULL,
  `pati_is_email_verified` tinyint(1) DEFAULT NULL,
  `pati_email_verified_at` datetime DEFAULT NULL,
  `pati_email_verification_skipped_at` datetime DEFAULT NULL,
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
INSERT INTO `patient` VALUES (1202512161,1,1,'Sahana','data/patient-profile-pictures/733f81fafeb84254b958ece59f111b16.png','123456789','1999-12-31',25,NULL,'#123 Vijayanagar',NULL,'571101','Banglore','Karnataka','India','6363703772',NULL,NULL,NULL,NULL,'9876543210','16102000.raghu2@gmail.com',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'$2a$10$iWx1sSqtzPmYhbkek6lFxe1OukP4Hi/3Ek8ucYJwcCnbTmT47IQQ2',NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-16 19:25:43',2,'2025-12-22 09:11:09'),(1202512171,1,1,'Sample Patient',NULL,NULL,'1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879877',NULL,NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:00:44',1,'2025-12-17 13:00:44'),(1202512172,1,1,'Sample Patient',NULL,'sdfsdfsdf','1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879878',NULL,NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:01:10',1,'2025-12-17 13:01:10'),(1202512173,1,1,'Sample Patient',NULL,'fdsfdsf','1999-12-31',25,NULL,'asddsdfdsf',NULL,'987654','ad','asdasda','sdasd','9879879879',NULL,NULL,NULL,NULL,'9879879878',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:02:37',1,'2025-12-17 13:02:37'),(1202512174,1,1,'sdfsdfs',NULL,'sdsdfdsdsfs','1999-12-31',25,NULL,'sdfdsfsdf','sdfsfsdf','987987','sdfsdffsdfsdf','sdfsdfsdf','sdfsdfdf','9879879874',NULL,NULL,NULL,NULL,'9879879877',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-17 13:04:33',1,'2025-12-17 13:04:33'),(1202512201,1,1,'Sanjana',NULL,'1234560','1999-12-31',25,NULL,'Kempegowdana Koppalu',NULL,'571104','Bannur','Karnataka','India','6363703778',NULL,NULL,NULL,NULL,'6363703778','raghavendra.kj@bluecrimson.in',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-20 11:32:45',1,'2025-12-20 11:32:45'),(1202512202,1,1,'sdfsfsdf',NULL,'12345608','1999-12-31',25,NULL,'Kempegowdana Koppalu','Opposite Shankaramutt, Shankarapuram','571101','Mysuru','Karnataka','India','6363703775',NULL,NULL,NULL,NULL,'6363703775','16102000.raghu2@gmail.com',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'$2a$10$d7yK29iPmMVSDs6fR54OSulw8NmUspka7P1/WJKWEuQeuNu4Bg7S.',NULL,1,'2025-12-21 02:41:06',NULL,NULL,0,0,1,NULL,NULL,1,'2025-12-20 18:48:13',1,'2025-12-21 02:41:06'),(1202512281,1,1,'Sanjana',NULL,'123456087','1999-12-31',25,NULL,'Kempegowdana Koppalu','Opposite Shankaramutt, Shankarapuram','571104','Bannur','Karnataka','India','6363703776',0,NULL,NULL,'9845679324','6363703772','16102000.raghu@gmail.com',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0,0,1,NULL,NULL,2,'2025-12-28 12:12:11',2,'2025-12-28 13:31:24');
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
-- Table structure for table `transcription_log`
--

DROP TABLE IF EXISTS `transcription_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transcription_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `user_type` varchar(50) DEFAULT NULL,
  `audio_file_path` varchar(512) DEFAULT NULL,
  `audio_file_name` varchar(255) DEFAULT NULL,
  `audio_file_size_bytes` bigint DEFAULT NULL,
  `input_prompt` text,
  `model_response` longtext,
  `status` varchar(50) DEFAULT NULL,
  `error_code` varchar(255) DEFAULT NULL,
  `error_message` varchar(1024) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `duration_ms` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_transcription_log_facility` (`facility_id`),
  KEY `idx_transcription_log_user` (`user_id`,`user_type`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transcription_log`
--

LOCK TABLES `transcription_log` WRITE;
/*!40000 ALTER TABLE `transcription_log` DISABLE KEYS */;
INSERT INTO `transcription_log` VALUES (1,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\c07b69a8395240809cda481f5536e80c.aac','recording.aac',175768,'Dictate visit notes including complaints, history, and examination findings.',NULL,'FAILED','AUDIO_FILE_READ_ERROR','C:\\Users\\16102\\AppData\\Local\\Temp\\tomcat.8080.1993393572511397013\\work\\Tomcat\\localhost\\ROOT\\upload_1e9900d2_5616_4923_a3ba_eeb9e6fb7f28_00000012.tmp','2025-12-30 14:29:43.634782',36),(2,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\02c7a306b76d47e8a2378519090cf00f.aac','recording.aac',75200,'Dictate visit notes including complaints, history, and examination findings.',NULL,'FAILED','AUDIO_FILE_READ_ERROR','C:\\Users\\16102\\AppData\\Local\\Temp\\tomcat.8080.1993393572511397013\\work\\Tomcat\\localhost\\ROOT\\upload_1e9900d2_5616_4923_a3ba_eeb9e6fb7f28_00000014.tmp','2025-12-30 14:40:38.079785',584446),(3,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\30b65c79b85349cbb1bb77ff8295b2ca.aac','recording.aac',206712,'Dictate visit notes including complaints, history, and examination findings.',NULL,'FAILED','API_CALL_FAILED','400 Bad Request on POST request for \"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent\": \"{<EOL>  \"error\": {<EOL>    \"code\": 400,<EOL>    \"message\": \"API key not valid. Please pass a valid API key.\",<EOL>    \"status\": \"INVALID_ARGUMENT\",<EOL>    \"details\": [<EOL>      {<EOL>        \"@type\": \"type.googleapis.com/google.rpc.ErrorInfo\",<EOL>        \"reason\": \"API_KEY_INVALID\",<EOL>        \"domain\": \"googleapis.com\",<EOL>        \"metadata\": {<EOL>          \"service\": \"generativelanguage.googleapis.com\"<EOL>        }<EOL>      },<EOL>      {<EOL>        \"@type\": \"type.googleapis.com/google.rpc.LocalizedMessage\",<EOL>        \"locale\": \"en-US\",<EOL>        \"message\": \"API key not valid. Please pass a valid API key.\"<EOL>      }<EOL>    ]<EOL>  }<EOL>}<EOL>\"','2025-12-30 14:43:10.727011',863),(4,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\b766dd8e149640d2b5602a299dc6f52e.aac','recording.aac',81002,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Okay, here are your visit notes based on the information provided. Please dictate further details as prompted.\\n\\n**Chief Complaint (CC):**\\nVomiting and nausea.\\n\\n**History of Present Illness (HPI):**\\nPatient presents with a chief complaint of vomiting and nausea.\\n*   **Onset:** (Please specify when the symptoms began.)\\n*   **Duration:** (How long have the symptoms been present?)\\n*   **Frequency:** (How often is the patient vomiting? How constant is the nausea?)\\n*   **Character of vomitus:** (e.g., undigested food, bile, blood, clear liquid)\\n*   **Associated symptoms:** (e.g., abdominal pain, diarrhea, fever, headache, dizziness, weakness, changes in appetite, weight loss)\\n*   **Aggravating factors:** (What makes the symptoms worse?)\\n*   **Alleviating factors:** (What, if anything, makes the symptoms better?)\\n*   **Prior episodes:** (Has the patient experienced similar symptoms before?)\\n*   **Recent exposures:** (Any recent travel, dietary changes, sick contacts?)\\n*   **Medications:** (Any new medications or changes to existing ones?)\\n\\n**Past Medical History (PMH):**\\n(Please dictate any relevant past medical conditions, surgeries, or hospitalizations.)\\n\\n**Social History (SH):**\\n(Please dictate relevant social history, e.g., smoking, alcohol, drug use, occupation, living situation.)\\n\\n**Family History (FH):**\\n(Please dictate any relevant family history of illness.)\\n\\n**Review of Systems (ROS):**\\n(Please dictate a comprehensive review of systems, including constitutional, HEENT, cardiovascular, respiratory, gastrointestinal, genitourinary, musculoskeletal, neurological, dermatological, endocrine, and psychiatric systems.)\\n\\n**Physical Examination (PE):**\\n(Please dictate your findings for each system, including general appearance, vital signs, and specific findings for HEENT, neck, cardiovascular, respiratory, abdominal, musculoskeletal, neurological, and skin examinations.)\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":427,\"totalTokenCount\":668,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":227},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"Z5hTabGmKoakqfkP2rDJyAg\"}','SUCCESS',NULL,NULL,'2025-12-30 14:46:24.187511',6884),(5,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\c5a3a715b8c747a9974d02edbe358540.aac','recording.aac',219283,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"I\'m sorry, but the audio provided does not contain any medical dictation for visit notes. It appears to be a conversation, with one speaker saying \\\"Okay, sir, you are calling me to re-assign some task\\\" (unclear, but sounds like this) and another speaker saying \\\"ಇಲ್ಲ ಅಂದ್ರೆ ಬಿದು ನಂದು ವಾಯ್ಸ್ ಬರ್ತಿಲ್ಲ\\\" which translates to \\\"Otherwise, my voice is not coming.\\\"\\n\\nTherefore, I cannot dictate visit notes based on this audio.\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":105,\"totalTokenCount\":381,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":262},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"s5pTaajdGKqyjuMP78qksAI\"}','SUCCESS',NULL,NULL,'2025-12-30 14:56:11.829942',5963),(6,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\9d2b5dc7d3da4f30ac176176e6d91532.aac','recording.aac',828493,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"I\'m sorry, but the audio provided does not contain medical visit notes, complaints, history, or examination findings. It appears to be a conversation about documentation, implementation, and pending tasks, primarily in Kannada and then switching to English. Therefore, I cannot dictate the requested information from this audio.\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":60,\"totalTokenCount\":181,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":107},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"9ZpTaYeTJfKxjuMP6NufwAI\"}','SUCCESS',NULL,NULL,'2025-12-30 14:57:17.950232',4711),(7,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\d14f0235b83d4b16a6ab75aa92637068.aac','recording.aac',78101,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Okay, here are the dictated visit notes:\\n\\n**Date:** October 26, 2023\\n**Time:** 10:30 AM\\n\\n**Patient Name:** Jane Doe\\n**DOB:** 05/15/1980\\n**MRN:** 1234567\\n\\n**Chief Complaint:** \\\"Worst headache I\'ve had in a long time.\\\"\\n\\n**History of Present Illness:**\\nMs. Doe is a 43-year-old female presenting with a severe headache that started approximately 2 days ago. She describes the headache as throbbing, bilateral, and primarily frontal, rating it as a 7 out of 10 in severity at its worst. She reports associated photophobia, phonophobia, and mild nausea, but denies vomiting. The headache is aggravated by bright lights and loud noises, and she finds some mild relief with rest in a dark room and over-the-counter ibuprofen. She denies any fever, neck stiffness, visual changes, focal weakness, numbness, or recent head trauma. She reports a history of migraines with aura, typically occurring infrequently, but states this episode is more severe and prolonged than her usual migraines. She took her prescribed sumatriptan yesterday with only minimal, temporary relief.\\n\\n**Review of Systems:**\\n*   **Constitutional:** Denies fever, chills, weight changes.\\n*   **HEENT:** Reports photophobia and phonophobia. Denies blurred vision, diplopia, ear pain, tinnitus, nasal congestion, or sore throat.\\n*   **Cardiovascular:** Denies chest pain, palpitations, or edema.\\n*   **Respiratory:** Denies cough or shortness of breath.\\n*   **Gastrointestinal:** Reports nausea. Denies abdominal pain, diarrhea, or constipation.\\n*   **Genitourinary:** Denies dysuria, frequency, or urgency.\\n*   **Musculoskeletal:** Denies joint pain, muscle aches, or neck stiffness.\\n*   **Neurological:** Reports headache, photophobia, phonophobia, and nausea. Denies dizziness, syncope, numbness, tingling, weakness, or gait disturbance.\\n*   **Psychiatric:** Denies anxiety or depression.\\n*   **Dermatologic:** Denies rash or itching.\\n*   **Endocrine:** Denies polyuria, polydipsia, heat or cold intolerance.\\n*   **Hematologic/Lymphatic:** Denies easy bruising/bleeding or lymphadenopathy.\\n\\n**Past Medical History:**\\n*   Hypertension\\n*   Migraine with aura (diagnosed 5 years ago)\\n\\n**Past Surgical History:**\\n*   Appendectomy (childhood)\\n\\n**Medications:**\\n*   Lisinopril 10 mg daily\\n*   Sumatriptan 50 mg PRN for migraines\\n\\n**Allergies:**\\n*   Penicillin (rash)\\n\\n**Family History:**\\n*   Mother: Migraines\\n*   Father: Hypertension\\n\\n**Social History:**\\n*   Non-smoker.\\n*   Occasional alcohol use (1-2 drinks per week).\\n*   Denies illicit drug use.\\n*   Works as an accountant.\\n*   Married with 2 children.\\n\\n**Physical Examination:**\\n*   **General:** Alert and oriented x3, appears uncomfortable but in no acute distress.\\n*   **Vitals:** BP 132/82 mmHg, HR 70 bpm, RR 16 bpm, Temp 98.4°F (oral), SpO2 99% on room air.\\n*   **HEENT:** Normocephalic, atraumatic. Pupils equal, round, reactive to light and accommodation. Extraocular movements intact. Conjunctivae clear. Fundi benign. Tympanic membranes clear. Nares patent. Oropharynx clear, moist mucous membranes.\\n*   **Neck:** Supple, no lymphadenopathy, no thyromegaly. No carotid bruits. No nuchal rigidity.\\n*   **Cardiovascular:** Regular rate and rhythm, S1S2 normal, no murmurs, rubs, or gallops.\\n*   **Respiratory:** Lungs clear to auscultation bilaterally, no wheezes, rales, or rhonchi. Normal respiratory effort.\\n*   **Abdomen:** Soft, non-tender, non-distended. Normoactive bowel sounds. No hepatosplenomegaly.\\n*   **Neurological:**\\n    *   **Mental Status:** Alert and oriented to person, place, and time. Speech clear.\\n    *   **Cranial Nerves:** II-XII intact. Gross vision intact. EOMI. Facial symmetry present. Hearing intact to whispered voice. Gag reflex present. Shoulder shrug and tongue protrusion strong.\\n    *   **Motor:** 5/5 strength in all four extremities. No pronator drift.\\n    *   **Sensory:** Intact to light touch, pinprick, vibration, and proprioception in all four extremities.\\n    *   **Reflexes:** 2+ and symmetric throughout.\\n    *   **Cerebellar:** Finger-to-nose intact, heel-to-shin intact. Romberg negative. Gait normal.\\n    *   **Meningeal Signs:** Brudzinski\'s and Kernig\'s signs negative.\\n\\n**Assessment:**\\n1.  Migraine with aura, acute exacerbation.\\n2.  Hypertension, well-controlled.\\n\\n**Plan:**\\n1.  Continue current home medications.\\n2.  Acute migraine management:\\n    *   Administer Sumatriptan 50 mg orally now.\\n    *   Administer Ondansetron 4 mg IV for nausea.\\n    *   Administer Ketorolac 30 mg IV for pain.\\n    *   Encourage rest in a dark, quiet room.\\n3.  Patient education provided regarding migraine triggers, lifestyle modifications including stress management, regular sleep, and hydration.\\n4.  Follow up with neurology if symptoms worsen or become more frequent.\\n5.  Return to clinic sooner if new or worsening symptoms, fever, neck stiffness, or focal neurological deficits develop.\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":1304,\"totalTokenCount\":2478,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":1160},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"QptTaZ3xCaikg8UP27-L0Qg\"}','SUCCESS',NULL,NULL,'2025-12-30 14:58:34.667500',15138),(8,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\cffd0cccf44a4639b982e0e49316fe10.aac','recording.aac',335323,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Based on the provided audio, it appears to be a recording discussing the audio transcription process itself, rather than patient visit notes. It states:\\n*   \\\"Okay, this is the audio file audio transcription.\\\"\\n*   \\\"which is useful for the audio recording.\\\"\\n*   \\\"That\'s it.\\\"\\n*   \\\"And this audio recording is happening in the background.\\\"\\n\\nThere are no complaints, history, or examination findings related to a patient in this audio. Please provide audio containing the actual patient visit details if you would like me to dictate notes.\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":114,\"totalTokenCount\":707,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":579},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"35xTadPYN5f4juMP1-uJoQY\"}','SUCCESS',NULL,NULL,'2025-12-30 15:05:28.252237',7062),(9,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\967a3d79120f4d03bd02489de342a127.aac','recording.aac',91639,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"**Chief Complaint:** Vomiting and nausea.\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":9,\"totalTokenCount\":154,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":131},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"aKNTafeRNNqng8UPvLOtyQg\"}','SUCCESS',NULL,NULL,'2025-12-30 15:33:21.605090',4793),(10,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\1193b040c5eb454780a2528015a9f403.aac','recording.aac',116781,'Dictate visit notes including complaints, history, and examination findings.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"**Complaints:**\\n*   Vomiting\\n*   Nausea\\n*   Diarrhea\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":14,\"candidatesTokenCount\":21,\"totalTokenCount\":102,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":14}],\"thoughtsTokenCount\":67},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"gaNTaZjRFdKrg8UP7f7giQI\"}','SUCCESS',NULL,NULL,'2025-12-30 15:33:45.898220',4229),(11,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\909d4c0e8e6f40e2825bed88cb5e9c31.aac','recording.aac',76167,'You are a medical transcription assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"complaints\\\": \\\"vomiting and nausea\\\"}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":595,\"candidatesTokenCount\":15,\"totalTokenCount\":742,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":595}],\"thoughtsTokenCount\":132},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"uqNTaYyXAvulg8UP_Ki2-AE\"}','SUCCESS',NULL,NULL,'2025-12-30 15:34:42.454115',4534),(12,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\7506d2718eaf4e9c879054fbaf689a6e.aac','recording.aac',250227,'You are a medical transcription assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"complaints\\\": \\\"vomiting and nausea\\\",\\n  \\\"lmp\\\": \\\"2024-05-21\\\",\\n  \\\"para\\\": \\\"2\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":595,\"candidatesTokenCount\":45,\"totalTokenCount\":1120,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":595}],\"thoughtsTokenCount\":480},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"2qNTaeT6Ee7-4-EPv_jV0Qg\"}','SUCCESS',NULL,NULL,'2025-12-30 15:35:14.651495',6868),(13,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\de037fb0760f4ba09d77180d5fd6ae72.aac','recording.aac',330488,'You are a form-filling assistant. The user will speak and you need to extract the following fields from their speech for a contact form:\r\n\r\n- name: The person\'s full name\r\n- email: Their email address\r\n- phone: Their phone number (optional)\r\n- message: Any message or content they want to include\r\n\r\nReturn ONLY a valid JSON object with these fields. Example:\r\n{\r\n    \"name\": \"John Doe\",\r\n    \"email\": \"john@example.com\",\r\n    \"phone\": \"555-1234\",\r\n    \"message\": \"I want to schedule an appointment\"\r\n}\r\n\r\nIf a field is not mentioned, use an empty string.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"name\\\": \\\"Raghavendra KJ\\\",\\n    \\\"email\\\": \\\"16102000@gmail.com\\\",\\n    \\\"phone\\\": \\\"6363703772\\\",\\n    \\\"message\\\": \\\"Hi, this is a test transcription.\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":165,\"candidatesTokenCount\":69,\"totalTokenCount\":337,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":165}],\"thoughtsTokenCount\":103},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"GatTaa-CHKaajuMP0Lf2mQs\"}','SUCCESS',NULL,NULL,'2025-12-30 16:06:09.751710',4554),(14,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\e5461bb1e10f440991addeccfd1cba5c.aac','recording.aac',120649,'You are a form-filling assistant. The user will speak and you need to extract the following fields from their speech for a contact form:\r\n\r\n- name: The person\'s full name\r\n- email: Their email address\r\n- phone: Their phone number (optional)\r\n- message: Any message or content they want to include\r\n\r\nReturn ONLY a valid JSON object with these fields. Example:\r\n{\r\n    \"name\": \"John Doe\",\r\n    \"email\": \"john@example.com\",\r\n    \"phone\": \"555-1234\",\r\n    \"message\": \"I want to schedule an appointment\"\r\n}\r\n\r\nIf a field is not mentioned, use an empty string.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"name\\\": \\\"Raghavendra KJ\\\",\\n    \\\"email\\\": \\\"16102000@gmail.com\\\",\\n    \\\"phone\\\": \\\"\\\",\\n    \\\"message\\\": \\\"\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":165,\"candidatesTokenCount\":50,\"totalTokenCount\":312,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":165}],\"thoughtsTokenCount\":97},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"MKtTact20quDxQ_t_uCJAg\"}','SUCCESS',NULL,NULL,'2025-12-30 16:06:32.907923',4902),(15,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\735a371e92b14045a6e4b23d88564bc3.aac','recording.aac',180603,'You are a form-filling assistant. The user will speak and you need to extract the following fields from their speech for a contact form:\r\n\r\n- name: The person\'s full name\r\n- email: Their email address\r\n- phone: Their phone number (optional)\r\n- message: Any message or content they want to include\r\n\r\nReturn ONLY a valid JSON object with these fields. Example:\r\n{\r\n    \"name\": \"John Doe\",\r\n    \"email\": \"john@example.com\",\r\n    \"phone\": \"555-1234\",\r\n    \"message\": \"I want to schedule an appointment\"\r\n}\r\n\r\nIf a field is not mentioned, use an empty string.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"name\\\": \\\"Raghavendra KJ\\\",\\n    \\\"email\\\": \\\"16102000@gmail.com\\\",\\n    \\\"phone\\\": \\\"6363703772\\\",\\n    \\\"message\\\": \\\"Hi\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":165,\"candidatesTokenCount\":63,\"totalTokenCount\":318,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":165}],\"thoughtsTokenCount\":90},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"oK5TafXVC6_e4-EPo87pqAQ\"}','SUCCESS',NULL,NULL,'2025-12-30 16:21:12.533066',6256),(16,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\06320fd84b2043c094a6be820450ae34.aac','recording.aac',373036,'You are a medical transcription assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitNumber\\\": \\\"1234\\\",\\n  \\\"visitTime\\\": \\\"12:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"vomiting and nausea\\\",\\n  \\\"lmp\\\": \\\"2023-10-21\\\",\\n  \\\"para\\\": \\\"2\\\",\\n  \\\"contraception\\\": \\\"iud\\\",\\n  \\\"papSmearDone\\\": \\\"no\\\",\\n  \\\"hpvTestDone\\\": \\\"no\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":595,\"candidatesTokenCount\":115,\"totalTokenCount\":1836,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":595}],\"thoughtsTokenCount\":1126},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"tK9TafWGKbOxjuMP1N3g6AM\"}','SUCCESS',NULL,NULL,'2025-12-30 16:25:48.954640',9062),(17,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\e685dbec07d049adb0081285d6feb2a2.aac','recording.aac',606083,'You are a medical transcription assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitNumber\\\": \\\"1234\\\",\\n  \\\"visitTime\\\": \\\"12:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"vomiting and diarrhea\\\",\\n  \\\"lmp\\\": \\\"2024-04-21\\\",\\n  \\\"para\\\": \\\"2\\\",\\n  \\\"contraception\\\": \\\"iud\\\",\\n  \\\"papSmearDone\\\": \\\"no\\\",\\n  \\\"menstrualPattern\\\": \\\"regular\\\",\\n  \\\"menarcheAge\\\": \\\"14\\\",\\n  \\\"flow\\\": \\\"heavy\\\",\\n  \\\"cycleLength\\\": \\\"28\\\",\\n  \\\"bleedingDuration\\\": \\\"2\\\",\\n  \\\"micturition\\\": \\\"normal\\\",\\n  \\\"bowels\\\": \\\"normal\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":595,\"candidatesTokenCount\":173,\"totalTokenCount\":1993,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":595}],\"thoughtsTokenCount\":1225},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"0c1TadmYLN3bqfkPluzoiQI\"}','SUCCESS',NULL,NULL,'2025-12-30 18:34:26.909828',10567),(18,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\48a3229bf64f4debbed78c7cc3424104.aac','recording.aac',139022,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"type_2\\\",\\n            \\\"since\\\": \\\"2020\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":69,\"totalTokenCount\":980,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":164},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"n_1UaYmeGNHZjuMPvbiY6QY\"}','SUCCESS',NULL,NULL,'2025-12-31 16:10:31.439321',5626),(19,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\f68f8e01e1da4da4b622f6b457041c94.aac','recording.aac',204778,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"type_2\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"hypertension\\\": {\\n            \\\"option\\\": \\\"essential\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"blood_transfusion\\\": {\\n            \\\"option\\\": \\\"single\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"thromboembolism\\\": {\\n            \\\"option\\\": \\\"dvt\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":208,\"totalTokenCount\":2311,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":1356},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"v_1UafjaN-3KjuMP3tiT4Qc\"}','SUCCESS',NULL,NULL,'2025-12-31 16:11:03.888420',10306),(20,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\422e0068384b4e0491a7b27617360c1f.aac','recording.aac',461033,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"\\\",\\n            \\\"since\\\": \\\"2021\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"eat less sugar and take insulin tablets\\\"\\n        },\\n        \\\"hypertension\\\": {\\n            \\\"option\\\": \\\"\\\",\\n            \\\"since\\\": \\\"2010\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"migraine\\\": {\\n            \\\"option\\\": \\\"\\\",\\n            \\\"since\\\": \\\"2006\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":172,\"totalTokenCount\":5390,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":4471},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"_f1Uab_6OvSQjuMP04Sv2AY\"}','SUCCESS',NULL,NULL,'2025-12-31 16:12:05.893053',24945),(21,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\1f082e46da374fc3a567b6b81a0e5745.aac','recording.aac',794648,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"\\\",\\n            \\\"since\\\": \\\"2010\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"continue the insulin dosage\\\"\\n        },\\n        \\\"asthma\\\": {\\n            \\\"option\\\": \\\"persistent\\\",\\n            \\\"since\\\": \\\"2020\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"have a regular checkups to monitor the condition and impact\\\"\\n        },\\n        \\\"hypertension\\\": {\\n            \\\"option\\\": \\\"\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"No\\\",\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":180,\"totalTokenCount\":1710,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":783},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"kf5UabjPM9LBjuMPv9HbmQc\"}','SUCCESS',NULL,NULL,'2025-12-31 16:14:40.152196',8305),(22,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\451208c7933941969c393074d6691da1.aac','recording.aac',584809,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"type_1\\\",\\n            \\\"since\\\": \\\"2021\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"asthma\\\": {\\n            \\\"option\\\": \\\"intermittent\\\",\\n            \\\"since\\\": \\\"2011\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"hypertension\\\": {\\n            \\\"option\\\": \\\"essential\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": null,\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":169,\"totalTokenCount\":1303,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":387},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"1v5UaYCACvfmjuMP-Ne60Qc\"}','SUCCESS',NULL,NULL,'2025-12-31 16:15:42.203806',6773),(23,1,1,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\4af00dfc6d8e43cd89bbf40ec66ed59d.aac','recording.aac',754034,'You are a medical form-filling assistant. The user will describe their past medical history. Extract the relevant conditions from their speech.\r\n\r\nAvailable conditions and their options:\r\n- diabetes (Diabetes): Valid options are \"type_1\" (Diabetes Type 1), \"type_2\" (Diabetes Type 2), \"gestational\" (Gestational Diabetes)\r\n- hypertension (Hypertension): Valid options are \"essential\" (Essential (Primary)), \"secondary\" (Secondary)\r\n- thyroid_dysfunction (Thyroid Dysfunction): Valid options are \"hypothyroidism\" (Hypothyroidism), \"hyperthyroidism\" (Hyperthyroidism), \"goiter\" (Goiter)\r\n- migraine (Migraine): Valid options are \"with_aura\" (Migraine with Aura), \"without_aura\" (Migraine without Aura)\r\n- cardiac (Cardiac): Valid options are \"cad\" (Coronary Artery Disease), \"heart_failure\" (Heart Failure), \"arrhythmia\" (Arrhythmia)\r\n- epilepsy (Epilepsy): Valid options are \"generalized\" (Generalized Seizures), \"focal\" (Focal Seizures)\r\n- asthma (Asthma): Valid options are \"intermittent\" (Intermittent), \"persistent\" (Persistent)\r\n- tb (TB (Tuberculosis)): Valid options are \"latent\" (Latent TB), \"active\" (Active TB), \"treated\" (Completed Treatment)\r\n- blood_transfusion (Blood Transfusion): Valid options are \"single\" (Single Episode), \"multiple\" (Multiple Episodes)\r\n- surgery (Surgery): Valid options are \"minor\" (Minor Surgery), \"major\" (Major Surgery)\r\n- thromboembolism (Thromboembolism): Valid options are \"dvt\" (Deep Vein Thrombosis (DVT)), \"pe\" (Pulmonary Embolism (PE))\r\n\r\nFor each condition mentioned, return the matching option key. If a condition is not mentioned or explicitly denied, use \"none\".\r\n\r\nAlso extract:\r\n- since: Year or duration (e.g., \"2020\", \"5 years\")\r\n- notes: Any additional notes mentioned\r\n- isRisk: \"Yes\" or \"No\" if the condition is a risk factor\r\n- planOfManagement: Any treatment or management plan mentioned\r\n\r\nReturn ONLY a valid JSON object with this structure:\r\n{\r\n    \"conditions\": {\r\n        \"<disease_key>\": {\r\n            \"option\": \"<option_key>\",\r\n            \"since\": \"<year or duration>\",\r\n            \"notes\": \"<any notes>\",\r\n            \"isRisk\": \"Yes\" | \"No\" | null,\r\n            \"planOfManagement\": \"<treatment plan>\"\r\n        }\r\n    }\r\n}\r\n\r\nExample: If user says \"I have Type 2 diabetes since 2018 and it\'s a risk factor, I\'m on Metformin\":\r\n{\r\n    \"conditions\": {\r\n        \"diabetes\": {\r\n            \"option\": \"type_2\",\r\n            \"since\": \"2018\",\r\n            \"notes\": \"\",\r\n            \"isRisk\": \"Yes\",\r\n            \"planOfManagement\": \"Metformin\"\r\n        }\r\n    }\r\n}\r\n\r\nOnly include conditions that are mentioned. Use empty strings for missing optional fields.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n    \\\"conditions\\\": {\\n        \\\"diabetes\\\": {\\n            \\\"option\\\": \\\"type_2\\\",\\n            \\\"since\\\": \\\"2022\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"continue the insulin dosage every month\\\"\\n        },\\n        \\\"hypertension\\\": {\\n            \\\"option\\\": \\\"secondary\\\",\\n            \\\"since\\\": \\\"\\\",\\n            \\\"notes\\\": \\\"\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        },\\n        \\\"asthma\\\": {\\n            \\\"option\\\": \\\"persistent\\\",\\n            \\\"since\\\": \\\"2022\\\",\\n            \\\"notes\\\": \\\"increases during winter seasons\\\",\\n            \\\"isRisk\\\": \\\"Yes\\\",\\n            \\\"planOfManagement\\\": \\\"\\\"\\n        }\\n    }\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":747,\"candidatesTokenCount\":181,\"totalTokenCount\":1287,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":747}],\"thoughtsTokenCount\":359},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"Iv9UadzdIvj-juMP-K-vgAc\"}','SUCCESS',NULL,NULL,'2025-12-31 16:16:58.442292',7344),(24,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\26452d002e99477d81983bc2ca96d46a.aac','recording.aac',209613,'You are a medical transcription assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitNumber\\\": \\\"1234\\\",\\n  \\\"visitTime\\\": \\\"12:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"vomiting and nausea\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":595,\"candidatesTokenCount\":57,\"totalTokenCount\":1120,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":595}],\"thoughtsTokenCount\":468},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"gKJXacfnF67QjuMP1fi3qQc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:18:32.271668',7398),(25,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\1bedf928de734cc6abc8d9399509d614.aac','recording.aac',114847,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N92.0\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":20,\"totalTokenCount\":1224,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":229},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"P6NXaaatN_v-4-EPm7SOmAc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:21:43.760412',4463),(26,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\0fe7980b14e24e438a915c1d6f880ecc.aac','recording.aac',234755,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":20,\"totalTokenCount\":1222,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":227},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"mqNXaaSZOtvQg8UPv86K0Qc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:23:14.989707',5432),(27,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\ce814bada09b4330a992ce741487cf7b.aac','recording.aac',92606,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":20,\"totalTokenCount\":1191,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":196},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"V6RXadOUO7694-EP_f6DqQc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:26:23.846294',11713),(28,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\1fa4ca6447a3480e82e94fe830422266.aac','recording.aac',337257,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"complaints\\\": \\\"Dysmenorrhea and active pelvic pain\\\",\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N94.6\\\",\\n    \\\"N80.9\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":55,\"totalTokenCount\":2065,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":1035},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"jqRXadahDtvDg8UPypqh8QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:27:18.071252',9739),(29,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\dbc7eaa278ce45f7ab8580fab0c77942.aac','recording.aac',228953,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N92.1\\\",\\n    \\\"R10.2\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":40,\"totalTokenCount\":2714,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":1699},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"vKRXaYvtOdvQg8UPv86K0Qc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:28:04.814037',12775),(30,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\0407b357e0834652b24d8db2a56c8837.aac','recording.aac',193174,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"N92.0\", \"N94.6\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\nCommon Gynecology ICD-10 Codes:\r\n- N92.0: Excessive/frequent menstruation (Menorrhagia)\r\n- N92.1: Excessive/frequent menstruation with irregular cycle\r\n- N94.6: Dysmenorrhea (Painful menstruation)\r\n- N80.0-N80.9: Endometriosis (use N80.9 for unspecified)\r\n- N91.0: Primary amenorrhea\r\n- N91.1: Secondary amenorrhea\r\n- N91.2: Amenorrhea, unspecified\r\n- N95.1: Menopausal/female climacteric states\r\n- N83.0: Follicular cyst of ovary\r\n- N83.2: Other ovarian cysts\r\n- N84.0: Polyp of corpus uteri\r\n- N85.0: Endometrial hyperplasia\r\n- O20.0: Threatened abortion\r\n- O26.9: Pregnancy-related condition, unspecified\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N92.1\\\",\\n    \\\"N94.6\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":975,\"candidatesTokenCount\":40,\"totalTokenCount\":1990,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":975}],\"thoughtsTokenCount\":975},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"B6ZXafCKAr-q4-EPxKWP8QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:33:34.914820',8387),(31,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\f00f35047c4144b286dde7907fc81031.aac','recording.aac',189306,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N92.6\\\",\\n    \\\"R10.2\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":40,\"totalTokenCount\":1019,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":237},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"pqZXaaSNNKWjg8UP3s_UyQY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:36:14.732327',5072),(32,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\315b362cd9c04dfc82f9f0bca8fe17c1.aac','recording.aac',209613,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N76.0\\\",\\n    \\\"N94.6\\\",\\n    \\\"N80.1\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":49,\"totalTokenCount\":1094,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":303},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"oKlXabboINvDg8UPy5qh8QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:48:56.411790',5408),(33,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\bd210b182b824fb49a2fc773bdcfc354.aac','recording.aac',181570,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N76.0\\\",\\n    \\\"N94.6\\\",\\n    \\\"N80.1\\\"\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":49,\"totalTokenCount\":1050,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":259},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"ualXaey6JZ6zjuMPheHQ2QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:49:21.391482',4825),(34,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\51bfad74eddc4220aa49c82b95317364.aac','recording.aac',291808,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N92.6\\\",\\n    \\\"R10.2\\\",\\n    \\\"N76.0\\\",\\n    \\\"N95.0\\\"\\n  ],\\n  \\\"menstrualPattern\\\": \\\"irregular\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":68,\"totalTokenCount\":1444,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":634},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"h6pXafiePJiR4-EP-ouRoAc\"}','SUCCESS',NULL,NULL,'2026-01-02 16:52:47.805030',7395),(35,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\729f27fd41614f71b9c757bac253a6e6.aac','recording.aac',889414,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitNumber\\\": \\\"1234\\\",\\n  \\\"visitTime\\\": \\\"15:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"vomiting and nausea\\\",\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N94.6\\\",\\n    \\\"N95.0\\\",\\n    \\\"N92.6\\\",\\n    \\\"R10.2\\\"\\n  ],\\n  \\\"lmp\\\": \\\"2023-09-21\\\",\\n  \\\"para\\\": \\\"2\\\",\\n  \\\"papSmearDone\\\": \\\"no\\\",\\n  \\\"hpvTestDone\\\": \\\"no\\\",\\n  \\\"menstrualPattern\\\": \\\"irregular\\\",\\n  \\\"menarcheAge\\\": \\\"14\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":175,\"totalTokenCount\":3308,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":2391},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"RKtXaYu8JsKxjuMP0LyZ2QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:55:56.558677',18510),(36,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\3d87f2ef8f9e4dff9204089d4e21ca8c.aac','recording.aac',403980,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitNumber\\\": \\\"1234\\\",\\n  \\\"visitTime\\\": \\\"15:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"vomiting and nausea\\\",\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N92.6\\\",\\n    \\\"R10.2\\\",\\n    \\\"N94.6\\\",\\n    \\\"N72\\\"\\n  ],\\n  \\\"menstrualPattern\\\": \\\"irregular\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":115,\"totalTokenCount\":1356,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":499},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"y6tXad-oIZ6X4-EPt6md6QY\"}','SUCCESS',NULL,NULL,'2026-01-02 16:58:11.398064',7446),(37,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\f0f3797796ed4e57b1b526b5e9b1813b.aac','recording.aac',463934,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"visitTime\\\": \\\"15:30\\\",\\n  \\\"seenBy\\\": \\\"Dr. Latha\\\",\\n  \\\"complaints\\\": \\\"omitting, nausea, and headache\\\",\\n  \\\"diagnosisIcd10Codes\\\": [\\n    \\\"N95.0\\\",\\n    \\\"N72\\\",\\n    \\\"N94.6\\\",\\n    \\\"N92.6\\\",\\n    \\\"R10.2\\\"\\n  ],\\n  \\\"menstrualPattern\\\": \\\"irregular\\\"\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":115,\"totalTokenCount\":2054,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":1197},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"SaxXadOvOMPEjuMPjcyVsQc\"}','SUCCESS',NULL,NULL,'2026-01-02 17:00:17.757002',10797),(38,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\86972f212b944606bf1021b1be8e1cb3.aac','recording.aac',96474,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":20,\"totalTokenCount\":913,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":151},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"b7FXad_sDobUqfkP3ZGdkQc\"}','SUCCESS',NULL,NULL,'2026-01-02 17:22:15.095747',4084),(39,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\e5ca2ac080dc4638ac7f0ec2b47fd3b1.aac','recording.aac',77134,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":20,\"totalTokenCount\":1035,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":273},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"f7FXad79I6a2juMPwZepkQc\"}','SUCCESS',NULL,NULL,'2026-01-02 17:22:31.397467',4629),(40,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\3051dff9006d4af68bcd7ea48f3dae38.aac','recording.aac',61662,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":20,\"totalTokenCount\":1173,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":411},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"MrJXabbsLoK5g8UPjNCy2Ac\"}','SUCCESS',NULL,NULL,'2026-01-02 17:25:30.541441',5001),(41,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\0a7d80905f3c40d7b15e847a744902a8.aac','recording.aac',77134,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":20,\"totalTokenCount\":1024,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":262},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"SLRXac_bJcKxjuMP0LyZ2QY\"}','SUCCESS',NULL,NULL,'2026-01-02 17:34:24.690364',4715),(42,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\c8ac497696bd4086812a317f59aa7f39.aac','recording.aac',81002,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnosisIcd10Codes: array of ICD-10 codes (e.g., [\"\", \"\"])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return ONLY the codes in the diagnosisIcd10Codes array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnosisIcd10Codes\": [\"N92.1\", \"N94.6\"], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnosisIcd10Codes\\\": [\\\"N94.6\\\"]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":742,\"candidatesTokenCount\":20,\"totalTokenCount\":930,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":742}],\"thoughtsTokenCount\":168},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"3rRXabXoBrSOjuMP9rrh0QY\"}','SUCCESS',NULL,NULL,'2026-01-02 17:36:53.894902',4394),(43,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\2e76b981b64849a983fa1b196d2dad28.aac','recording.aac',103243,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnoses: array of objects with {icd10_code, name} (e.g., [{\"icd10_code\": \"N92.0\", \"name\": \"Menorrhagia\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return BOTH the code and the condition name in the diagnoses array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnoses\": [{\"icd10_code\": \"N92.1\", \"name\": \"Irregular menstrual cycle\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"complaints\\\": \\\"Patient complains about dysmenorrhea.\\\",\\n  \\\"diagnoses\\\": [\\n    {\\n      \\\"icd10_code\\\": \\\"N94.6\\\",\\n      \\\"name\\\": \\\"Dysmenorrhea\\\"\\n    }\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":816,\"candidatesTokenCount\":65,\"totalTokenCount\":1854,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":816}],\"thoughtsTokenCount\":973},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"87ZXaZGjCuSvjuMPteeC0AY\"}','SUCCESS',NULL,NULL,'2026-01-02 17:45:46.977830',10577),(44,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\48dc319beca44751bf709d02dcf6f79e.aac','recording.aac',207679,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnoses: array of objects with {icd10_code, name} (e.g., [{\"icd10_code\": \"N92.0\", \"name\": \"Menorrhagia\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return BOTH the code and the condition name in the diagnoses array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnoses\": [{\"icd10_code\": \"N92.1\", \"name\": \"Irregular menstrual cycle\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\n  \\\"diagnoses\\\": [\\n    {\\n      \\\"icd10_code\\\": \\\"R11.10\\\",\\n      \\\"name\\\": \\\"Vomiting, unspecified\\\"\\n    },\\n    {\\n      \\\"icd10_code\\\": \\\"N94.6\\\",\\n      \\\"name\\\": \\\"Dysmenorrhea, unspecified\\\"\\n    },\\n    {\\n      \\\"icd10_code\\\": \\\"R51.9\\\",\\n      \\\"name\\\": \\\"Headache, unspecified\\\"\\n    }\\n  ]\\n}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":816,\"candidatesTokenCount\":123,\"totalTokenCount\":1434,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":816}],\"thoughtsTokenCount\":495},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"H7dXaZnZH4X1juMP99SLiAo\"}','SUCCESS',NULL,NULL,'2026-01-02 17:46:31.269198',5930),(45,1,5,'STAFF','D:\\RKJ\\Projects\\Aryamba_ClinicMgmt\\clinicmgmt_backend_springboot\\data\\transcriptions\\923a453299c9403fa5de48fb1934062c.aac','recording.aac',122583,'You are a medical transcription and coding assistant. Listen to the doctor\'s dictation and extract structured data to fill a gynecology patient form.\r\n\r\nReturn ONLY a valid JSON object with the fields that were mentioned. Do not include fields that were not mentioned.\r\n\r\nAvailable form fields and their valid values:\r\n\r\n**Visit Details:**\r\n- visitNumber: string (e.g., \"1\", \"2\")\r\n- visitTime: string in HH:MM format\r\n- seenBy: string (doctor\'s name)\r\n\r\n**Present Complaint:**\r\n- complaints: string (free text description)\r\n\r\n**Diagnosis (ICD-10 Codes):**\r\n- diagnoses: array of objects with {icd10_code, name} (e.g., [{\"icd10_code\": \"N92.0\", \"name\": \"Menorrhagia\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}])\r\n\r\nIMPORTANT - ICD-10 CODE EXTRACTION:\r\nYou are trained in ICD-10-CM medical coding. When the doctor mentions diagnoses or conditions:\r\n1. Identify each medical condition mentioned\r\n2. Map it to the correct ICD-10 code using your medical coding knowledge\r\n3. Return BOTH the code and the condition name in the diagnoses array\r\n\r\n**Obstetric History:**\r\n- lmp: date string in YYYY-MM-DD format (Last Menstrual Period)\r\n- para: string (e.g., \"2\", \"G2P1\")\r\n- contraception: one of [\"none\", \"pill\", \"iud\", \"implant\", \"injection\", \"other\"]\r\n\r\n**Cervical Screening:**\r\n- papSmearDone: one of [\"yes\", \"no\"]\r\n- lastPapSmearDate: date string in YYYY-MM-DD format\r\n- papSmearResult: one of [\"normal\", \"abnormal\", \"inadequate\", \"pending\"]\r\n- hpvTestDone: one of [\"yes\", \"no\"]\r\n- lastHpvTestDate: date string in YYYY-MM-DD format\r\n- hpvResult: one of [\"negative\", \"positive\", \"pending\"]\r\n\r\n**Menstrual Pattern:**\r\n- menstrualPattern: one of [\"regular\", \"irregular\", \"amenorrhea\"]\r\n- menarcheAge: string (age number)\r\n- flow: one of [\"light\", \"moderate\", \"heavy\", \"variable\"]\r\n- cycleLength: string (days number)\r\n- bleedingDuration: string (days number)\r\n- painWithPeriods: one of [\"none\", \"mild\", \"moderate\", \"severe\"]\r\n- interMenstrualBleeding: one of [\"yes\", \"no\"]\r\n\r\n**Other Symptoms:**\r\n- micturition: one of [\"normal\", \"frequency\", \"urgency\", \"dysuria\", \"incontinence\"]\r\n- micturitionComments: string\r\n- bowels: one of [\"normal\", \"constipation\", \"diarrhea\", \"irregular\"]\r\n- bowelsComments: string\r\n\r\nExample response:\r\n{\"complaints\": \"Patient presents with irregular periods for 3 months\", \"diagnoses\": [{\"icd10_code\": \"N92.1\", \"name\": \"Irregular menstrual cycle\"}, {\"icd10_code\": \"N94.6\", \"name\": \"Dysmenorrhea\"}], \"menstrualPattern\": \"irregular\", \"flow\": \"heavy\", \"painWithPeriods\": \"moderate\"}\r\n\r\nIMPORTANT: Return ONLY the JSON object, no other text.','{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"```json\\n{\\\"diagnoses\\\": [{\\\"icd10_code\\\": \\\"N94.6\\\", \\\"name\\\": \\\"Dysmenorrhea\\\"}]}\\n```\"}],\"role\":\"model\"},\"finishReason\":\"STOP\",\"index\":0}],\"usageMetadata\":{\"promptTokenCount\":816,\"candidatesTokenCount\":33,\"totalTokenCount\":1145,\"promptTokensDetails\":[{\"modality\":\"TEXT\",\"tokenCount\":816}],\"thoughtsTokenCount\":296},\"modelVersion\":\"gemini-2.5-flash\",\"responseId\":\"acFXafzXFJSIjuMPk9fe6Ac\"}','SUCCESS',NULL,NULL,'2026-01-02 18:30:25.042382',5439);
/*!40000 ALTER TABLE `transcription_log` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_password`
--

LOCK TABLES `user_password` WRITE;
/*!40000 ALTER TABLE `user_password` DISABLE KEYS */;
INSERT INTO `user_password` VALUES (1,'STAFF',5,NULL,'TOKEN','08006062b9284e11b234be0e281bb699','2026-01-01 19:36:38','2026-01-02 19:36:38',1);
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
  `action_id` varchar(32) NOT NULL,
  `facility_id` bigint NOT NULL,
  `staff_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `intent` varchar(50) NOT NULL,
  `email` varchar(60) DEFAULT NULL,
  `status` enum('PENDING','VERIFIED','EXPIRED') NOT NULL,
  `expires_at` datetime NOT NULL,
  `verified_at` datetime DEFAULT NULL,
  `ip_address` varchar(45) NOT NULL,
  `user_agent` varchar(500) NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`verification_id`),
  UNIQUE KEY `uk_verification_action_id` (`action_id`),
  KEY `idx_verification_status_expires` (`status`,`expires_at`),
  KEY `idx_verification_facility_staff` (`facility_id`,`staff_id`),
  KEY `idx_verification_facility_patient` (`facility_id`,`patient_id`),
  KEY `idx_verification_email_created` (`email`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `verification`
--

LOCK TABLES `verification` WRITE;
/*!40000 ALTER TABLE `verification` DISABLE KEYS */;
INSERT INTO `verification` VALUES (3,'2bb6dd3286ba43c28b8d762b3b2e092c',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 12:28:54',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 12:18:54','2026-01-01 12:18:54'),(4,'6bfcd52899e64d3b89d78470a86537e6',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 12:53:00',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 12:43:00','2026-01-01 12:43:00'),(5,'37485d9378e746b6bf93297551762e2b',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:07:00',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 12:57:00','2026-01-01 12:57:00'),(6,'523d1ca4025347969053fc8dbb75965e',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:09:14','2026-01-01 13:05:24','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 12:59:14','2026-01-01 13:05:24'),(7,'c9e50d09a32b4b489341a65768601138',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:17:44','2026-01-01 13:07:57','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:07:44','2026-01-01 13:07:57'),(8,'44b173ae61c24ee5b0598854048cbce2',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:24:03','2026-01-01 13:14:20','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:14:03','2026-01-01 13:14:20'),(9,'2806433e2edb4865ac090cb138fafc55',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:24:30','2026-01-01 13:15:14','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:14:30','2026-01-01 13:15:14'),(10,'584898aa24ed43f2bae3d226b9451b66',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:25:21',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:15:21','2026-01-01 13:15:21'),(11,'1c1eaae603ee42459cf8c071fd318595',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:28:15',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:18:15','2026-01-01 13:18:15'),(12,'3358a93b5dd042f5a7ed31180debba4f',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:29:03','2026-01-01 13:19:22','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:19:03','2026-01-01 13:19:22'),(13,'16afc6ab118148289f61708f5d512371',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:29:26',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:19:26','2026-01-01 13:19:26'),(14,'da0e2a460cb3469fa8ec80b68baf933b',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:30:33','2026-01-01 13:20:57','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:20:33','2026-01-01 13:21:17'),(15,'84944caa87464b61b16f837218c68db6',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:32:02','2026-01-01 13:22:22','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:22:02','2026-01-01 13:23:11'),(16,'205ae8d2565a43c28d1737dc6a983aad',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:33:59',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:23:59','2026-01-01 13:23:59'),(17,'9c5d3dee890f4e689858b14b2141f38d',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:35:01','2026-01-01 13:25:38','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:25:01','2026-01-01 13:27:00'),(18,'d3e3f88eeeea479f91967d225d0decd8',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 13:43:02','2026-01-01 13:33:39','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:33:02','2026-01-01 13:33:46'),(19,'c9b1c254a0f449e8889e9344387775ab',1,2,NULL,'UPDATE_EMAIL','enouplus@gmail.com','VERIFIED','2026-01-01 13:44:23','2026-01-01 13:34:37','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:34:23','2026-01-01 13:34:37'),(20,'325f0a0c1d0c4836ae830a0057fcf69c',1,2,NULL,'UPDATE_EMAIL','enouplus@gmail.com','VERIFIED','2026-01-01 13:45:01','2026-01-01 13:35:18','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:35:01','2026-01-01 13:35:18'),(21,'381df3d9eb1a45908b35cc2e4289110c',1,2,NULL,'UPDATE_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 13:45:48',NULL,'0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 13:35:48','2026-01-01 13:35:48'),(22,'89267c8f917f40babc895227230cc4fb',1,2,NULL,'UPDATE_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 14:44:09','2026-01-01 14:35:33','0:0:0:0:0:0:0:1','PostmanRuntime/7.51.0','2026-01-01 14:34:09','2026-01-01 14:35:33'),(23,'2bdf1492bdcd4957bf2746901ad7b8d4',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 14:53:59',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 14:43:59','2026-01-01 14:43:59'),(24,'35993e9bbf034c578874b82111b096c8',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 14:54:05',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 14:44:05','2026-01-01 14:44:05'),(25,'308a0056950e4bc89610841df2552181',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 14:55:17','2026-01-01 14:45:40','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 14:45:17','2026-01-01 14:45:40'),(26,'ced2c5327c044a18971d4284c4e5054d',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:47:31',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:37:31','2026-01-01 16:37:31'),(27,'0b401c6e6d034202b5bd9a7dfb0babb5',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:48:23',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:38:23','2026-01-01 16:38:23'),(28,'51a0fc4b3ec64d6aaf262979bc5006ad',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:48:37',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:38:37','2026-01-01 16:38:37'),(29,'fb9b9defcda245a3ab2a405a4cefbd20',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:48:55',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:38:55','2026-01-01 16:38:55'),(30,'954a6b3d8cda4c2ca372f7562a40fb66',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:49:14',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:39:14','2026-01-01 16:39:14'),(31,'2ac2bf73b4a54cc093fa8b90b807e0f5',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 16:49:27','2026-01-01 16:39:44','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:39:27','2026-01-01 16:39:44'),(32,'bdc8c6886d8e43e682c0951f7bb1c99f',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:51:00',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:41:00','2026-01-01 16:41:00'),(33,'9de14d9942ed4c9294a10ed6001d0051',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 16:51:49','2026-01-01 16:42:01','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:41:49','2026-01-01 16:42:01'),(34,'0cb22c55ece5416b8bf0411eb71c90ae',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 16:53:10','2026-01-01 16:43:22','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:43:10','2026-01-01 16:43:22'),(35,'473bb7397721459abca5dac49f6a0242',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:54:03',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:44:03','2026-01-01 16:44:03'),(36,'c5df5afb20014ec482a19543982b624e',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:55:51',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:45:51','2026-01-01 16:45:51'),(37,'11f4195bc428436daf1a6c14a5cb9294',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:56:33',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:46:33','2026-01-01 16:46:33'),(38,'eca7c3ac36cb48e8a850a511be9fb4cc',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:56:38',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:46:38','2026-01-01 16:46:38'),(39,'9657750080374019b269c91b7c534f42',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 16:56:50',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:46:50','2026-01-01 16:46:50'),(40,'6652072fd280449fb78891efdf599c05',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:02:13',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:52:13','2026-01-01 16:52:13'),(41,'f251705e943a4b7db030f9754fa49cbe',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:03:53',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:53:53','2026-01-01 16:53:53'),(42,'e5ee8b94aeff464badb9e3c1b1548ddc',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:06:16',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:56:16','2026-01-01 16:56:16'),(43,'468832b9101944b79a6bfd516d9e9f6a',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:06:43',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:56:43','2026-01-01 16:56:43'),(44,'df795beb96494490a8693cbc701f6dca',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:06:47',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:56:47','2026-01-01 16:56:47'),(45,'4799a54ef0e44e6f93aa676681ec1449',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:07:21',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 16:57:21','2026-01-01 16:57:21'),(46,'bd64c9328f85439c95d4cf90465c8f7a',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:16:42',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:06:42','2026-01-01 17:06:42'),(47,'91194ac657e24d15b4a0a72a19400fb3',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:16:45',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:06:45','2026-01-01 17:06:45'),(48,'42a23e1180f34f35bb296448f52efb7d',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:18:11',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:08:11','2026-01-01 17:08:11'),(49,'37e85934931d4e47ae086952216e4caa',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:20:12',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:10:12','2026-01-01 17:10:12'),(50,'56bd9b1e2fc24a6cba7c258cf94e9957',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 17:26:07',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:16:07','2026-01-01 17:16:07'),(51,'ad3dd9a66079413cbbb2aa5971291147',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-01 17:29:16','2026-01-01 17:19:27','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 17:19:16','2026-01-01 17:19:27'),(52,'5cd2ff65f92b4a33824dee2cafb51563',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','PENDING','2026-01-01 18:56:48',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 18:46:48','2026-01-01 18:46:48'),(53,'d41da5b89cb646afa31e1a950ef74cb2',1,3,NULL,'VERIFY_EMAIL','raghava.indra.kj@bluecrimson.in','VERIFIED','2026-01-01 19:33:30','2026-01-01 19:23:44','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:23:30','2026-01-01 19:23:44'),(54,'dfc8ad0354e446d99cebeb11ad0185a6',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','PENDING','2026-01-01 19:49:38',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:39:38','2026-01-01 19:39:38'),(55,'abf2390ec76a4a28ab9187a671bd4c72',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 19:53:24','2026-01-01 19:43:54','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:43:24','2026-01-01 19:43:54'),(56,'35b78d1360b94284be1a45af1e122436',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 19:58:04','2026-01-01 19:48:29','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:48:04','2026-01-01 19:48:29'),(57,'187618340a75494787f0fd7212634474',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:00:12','2026-01-01 19:50:43','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:50:12','2026-01-01 19:50:43'),(58,'60c73a77fdb340f6b970a9e66edefc9d',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:02:10','2026-01-01 19:52:34','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:52:10','2026-01-01 19:52:34'),(59,'b1e5e958202c44f99d4da6430171c6da',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:03:15','2026-01-01 19:53:42','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:53:15','2026-01-01 19:53:42'),(60,'3a78f369611949498063d0d217c518a2',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:04:42','2026-01-01 19:55:08','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:54:42','2026-01-01 19:55:08'),(61,'5a7f34db543a44ef9849fffedcbaf9fb',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:06:02','2026-01-01 19:56:30','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 19:56:02','2026-01-01 19:56:30'),(62,'b662cd13a2ab48a4b6b86084ca3695f7',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-01 20:14:16','2026-01-01 20:04:41','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-01 20:04:16','2026-01-01 20:04:41'),(63,'6c4a33ccc2aa472bb6005296439dd788',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-02 08:36:53','2026-01-02 08:27:21','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 08:26:53','2026-01-02 08:27:21'),(64,'4626e198b8ca4a26af34b187ca67233f',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-02 09:02:43','2026-01-02 08:53:09','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 08:52:43','2026-01-02 08:53:09'),(65,'4bc296b09d3d426aa033f62357e8c569',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-02 13:04:08','2026-01-02 12:54:55','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 12:54:08','2026-01-02 12:54:55'),(66,'49b00fbc7a4942a4a3dd883e2c8ee764',1,1,NULL,'VERIFY_EMAIL','admin@gmail.com','PENDING','2026-01-02 13:10:11',NULL,'127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 13:00:11','2026-01-02 13:00:11'),(67,'e424026269cb41f488c0368ad9a5decf',1,2,NULL,'VERIFY_EMAIL','16102000.raghu@gmail.com','VERIFIED','2026-01-02 13:10:44','2026-01-02 13:01:06','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 13:00:44','2026-01-02 13:01:06'),(68,'36f76156c70641a99bd219aab090627c',1,5,NULL,'VERIFY_EMAIL','raghavendra.kj@bluecrimson.in','VERIFIED','2026-01-02 15:21:30','2026-01-02 15:12:05','127.0.0.1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36','2026-01-02 15:11:30','2026-01-02 15:12:05');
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
-- Table structure for table `verification_otp`
--

DROP TABLE IF EXISTS `verification_otp`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification_otp` (
  `verification_otp_id` bigint NOT NULL AUTO_INCREMENT,
  `verification_id` bigint NOT NULL,
  `otp` varchar(10) NOT NULL,
  `otp_expires_at` datetime NOT NULL,
  `status` enum('SENT','VERIFIED','EXPIRED','FAILED') NOT NULL,
  `attempts` int NOT NULL,
  `delivery_status` varchar(45) NOT NULL,
  `delivery_fail_reason` text,
  `verified_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`verification_otp_id`),
  KEY `idx_verification_otp_verification_status` (`verification_id`,`status`,`otp_expires_at`,`created_at`),
  KEY `idx_verification_otp_code_status` (`otp`,`status`),
  CONSTRAINT `fk_verification_otp_verification` FOREIGN KEY (`verification_id`) REFERENCES `verification` (`verification_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=82 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `verification_otp`
--

LOCK TABLES `verification_otp` WRITE;
/*!40000 ALTER TABLE `verification_otp` DISABLE KEYS */;
INSERT INTO `verification_otp` VALUES (1,3,'346525','2026-01-01 12:28:54','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:18:54'),(2,4,'778745','2026-01-01 12:53:00','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:43:00'),(3,4,'492999','2026-01-01 12:57:03','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:47:03'),(4,4,'011275','2026-01-01 12:57:07','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:47:08'),(5,4,'890040','2026-01-01 12:57:10','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:47:10'),(6,4,'436603','2026-01-01 12:57:12','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:47:12'),(7,5,'097334','2026-01-01 13:07:00','SENT',0,'PENDING',NULL,NULL,'2026-01-01 12:57:00'),(8,6,'213859','2026-01-01 13:09:14','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:05:24','2026-01-01 12:59:14'),(9,7,'726790','2026-01-01 13:17:44','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:07:57','2026-01-01 13:07:44'),(10,8,'826618','2026-01-01 13:24:03','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:14:20','2026-01-01 13:14:03'),(11,9,'163639','2026-01-01 13:24:30','VERIFIED',1,'PENDING',NULL,'2026-01-01 13:15:14','2026-01-01 13:14:30'),(12,10,'167002','2026-01-01 13:25:21','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:15:21'),(13,11,'444684','2026-01-01 13:28:15','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:18:15'),(14,12,'376621','2026-01-01 13:29:03','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:19:22','2026-01-01 13:19:03'),(15,13,'251657','2026-01-01 13:29:26','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:19:26'),(16,14,'917941','2026-01-01 13:30:33','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:20:57','2026-01-01 13:20:33'),(17,15,'563969','2026-01-01 13:32:02','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:22:22','2026-01-01 13:22:02'),(18,16,'426879','2026-01-01 13:33:59','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:23:59'),(19,17,'763967','2026-01-01 13:35:01','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:25:38','2026-01-01 13:25:01'),(20,18,'521669','2026-01-01 13:43:02','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:33:39','2026-01-01 13:33:02'),(21,19,'287077','2026-01-01 13:44:23','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:34:37','2026-01-01 13:34:23'),(22,20,'345996','2026-01-01 13:45:01','VERIFIED',0,'PENDING',NULL,'2026-01-01 13:35:18','2026-01-01 13:35:01'),(23,21,'938819','2026-01-01 13:45:48','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:35:48'),(24,21,'911288','2026-01-01 13:46:04','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:36:04'),(25,21,'663471','2026-01-01 13:46:07','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:36:07'),(26,21,'712973','2026-01-01 13:46:09','SENT',0,'PENDING',NULL,NULL,'2026-01-01 13:36:09'),(27,22,'606895','2026-01-01 14:44:09','VERIFIED',0,'PENDING',NULL,'2026-01-01 14:35:33','2026-01-01 14:34:09'),(28,23,'397155','2026-01-01 14:53:59','SENT',0,'PENDING',NULL,NULL,'2026-01-01 14:43:59'),(29,24,'269097','2026-01-01 14:54:05','SENT',0,'PENDING',NULL,NULL,'2026-01-01 14:44:05'),(30,25,'400904','2026-01-01 14:55:17','SENT',0,'PENDING',NULL,NULL,'2026-01-01 14:45:17'),(31,25,'365788','2026-01-01 14:55:31','VERIFIED',0,'PENDING',NULL,'2026-01-01 14:45:40','2026-01-01 14:45:31'),(32,26,'894148','2026-01-01 16:47:31','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:37:31'),(33,27,'955248','2026-01-01 16:48:23','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:38:23'),(34,28,'261369','2026-01-01 16:48:37','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:38:37'),(35,29,'938700','2026-01-01 16:48:55','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:38:55'),(36,30,'471382','2026-01-01 16:49:14','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:39:14'),(37,31,'433928','2026-01-01 16:49:27','VERIFIED',0,'PENDING',NULL,'2026-01-01 16:39:44','2026-01-01 16:39:27'),(38,32,'975936','2026-01-01 16:51:00','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:41:00'),(39,33,'212491','2026-01-01 16:51:49','VERIFIED',0,'PENDING',NULL,'2026-01-01 16:42:01','2026-01-01 16:41:49'),(40,34,'730574','2026-01-01 16:53:10','VERIFIED',0,'PENDING',NULL,'2026-01-01 16:43:22','2026-01-01 16:43:10'),(41,35,'790763','2026-01-01 16:54:03','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:44:03'),(42,36,'734849','2026-01-01 16:55:51','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:45:51'),(43,37,'474519','2026-01-01 16:56:33','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:46:33'),(44,38,'824104','2026-01-01 16:56:38','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:46:38'),(45,39,'329846','2026-01-01 16:56:50','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:46:50'),(46,40,'929733','2026-01-01 17:02:13','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:52:13'),(47,40,'992419','2026-01-01 17:03:37','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:53:37'),(48,41,'400344','2026-01-01 17:03:53','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:53:53'),(49,42,'172566','2026-01-01 17:06:16','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:56:16'),(50,43,'236679','2026-01-01 17:06:43','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:56:43'),(51,44,'469614','2026-01-01 17:06:47','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:56:47'),(52,45,'394421','2026-01-01 17:07:21','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:21'),(53,45,'183371','2026-01-01 17:07:53','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:53'),(54,45,'108253','2026-01-01 17:07:56','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:56'),(55,45,'867415','2026-01-01 17:07:56','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:56'),(56,45,'470035','2026-01-01 17:07:57','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:57'),(57,45,'308694','2026-01-01 17:07:57','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:57:57'),(58,45,'355829','2026-01-01 17:08:04','SENT',0,'PENDING',NULL,NULL,'2026-01-01 16:58:04'),(59,46,'025488','2026-01-01 17:16:42','SENT',0,'PENDING',NULL,NULL,'2026-01-01 17:06:42'),(60,47,'464814','2026-01-01 17:16:45','SENT',0,'PENDING',NULL,NULL,'2026-01-01 17:06:45'),(61,48,'559612','2026-01-01 17:18:11','SENT',0,'PENDING',NULL,NULL,'2026-01-01 17:08:11'),(62,49,'858052','2026-01-01 17:20:12','SENT',0,'PENDING',NULL,NULL,'2026-01-01 17:10:12'),(63,50,'423738','2026-01-01 17:26:07','SENT',0,'PENDING',NULL,NULL,'2026-01-01 17:16:07'),(64,51,'520077','2026-01-01 17:29:16','VERIFIED',0,'PENDING',NULL,'2026-01-01 17:19:27','2026-01-01 17:19:16'),(65,52,'993241','2026-01-01 18:56:48','SENT',0,'PENDING',NULL,NULL,'2026-01-01 18:46:48'),(66,53,'805084','2026-01-01 19:33:30','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:23:44','2026-01-01 19:23:30'),(67,54,'905965','2026-01-01 19:49:38','SENT',0,'PENDING',NULL,NULL,'2026-01-01 19:39:38'),(68,55,'087574','2026-01-01 19:53:24','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:43:54','2026-01-01 19:43:24'),(69,56,'554021','2026-01-01 19:58:04','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:48:29','2026-01-01 19:48:04'),(70,57,'081537','2026-01-01 20:00:12','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:50:43','2026-01-01 19:50:12'),(71,58,'203696','2026-01-01 20:02:10','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:52:34','2026-01-01 19:52:10'),(72,59,'237933','2026-01-01 20:03:15','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:53:42','2026-01-01 19:53:15'),(73,60,'834024','2026-01-01 20:04:42','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:55:08','2026-01-01 19:54:42'),(74,61,'870732','2026-01-01 20:06:02','VERIFIED',0,'PENDING',NULL,'2026-01-01 19:56:30','2026-01-01 19:56:02'),(75,62,'331806','2026-01-01 20:14:16','VERIFIED',0,'PENDING',NULL,'2026-01-01 20:04:41','2026-01-01 20:04:16'),(76,63,'699573','2026-01-02 08:36:53','VERIFIED',0,'PENDING',NULL,'2026-01-02 08:27:21','2026-01-02 08:26:53'),(77,64,'534114','2026-01-02 09:02:43','VERIFIED',0,'PENDING',NULL,'2026-01-02 08:53:09','2026-01-02 08:52:43'),(78,65,'309687','2026-01-02 13:04:08','VERIFIED',0,'PENDING',NULL,'2026-01-02 12:54:55','2026-01-02 12:54:08'),(79,66,'623550','2026-01-02 13:10:11','SENT',0,'PENDING',NULL,NULL,'2026-01-02 13:00:11'),(80,67,'699953','2026-01-02 13:10:44','VERIFIED',0,'PENDING',NULL,'2026-01-02 13:01:06','2026-01-02 13:00:44'),(81,68,'987453','2026-01-02 15:21:30','VERIFIED',0,'PENDING',NULL,'2026-01-02 15:12:05','2026-01-02 15:11:30');
/*!40000 ALTER TABLE `verification_otp` ENABLE KEYS */;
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

-- Dump completed on 2026-01-02 19:05:08
