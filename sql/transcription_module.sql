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
  KEY `idx_transcription_log_user` (`user_id`, `user_type`)
);
