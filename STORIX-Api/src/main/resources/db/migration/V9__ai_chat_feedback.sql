-- AI 작품 검색 결과 피드백 · 신고. 순위 · pipelineVersion 은 답변 메시지와 조인
-- recommended_works_id 는 답변 기록 그대로라 작품 병합 때 안 옮김
CREATE TABLE `ai_chat_feedbacks` (
  `ai_chat_feedback_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `ai_chat_message_id` bigint NOT NULL,
  `recommended_works_id` bigint NOT NULL,
  `feedback` enum('HELPFUL','NOT_HELPFUL') NOT NULL,
  PRIMARY KEY (`ai_chat_feedback_id`),
  UNIQUE KEY `uk_ai_chat_feedback_user_message_works` (`user_id`,`ai_chat_message_id`,`recommended_works_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ai_chat_reports` (
  `ai_chat_report_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `ai_chat_message_id` bigint NOT NULL,
  `recommended_works_id` bigint DEFAULT NULL,
  `reason` enum('WRONG_INFO','IRRELEVANT','INAPPROPRIATE','ETC') NOT NULL,
  `detail` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`ai_chat_report_id`),
  KEY `idx_ai_chat_report_message` (`ai_chat_message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
