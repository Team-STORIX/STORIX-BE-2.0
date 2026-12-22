-- 읽는 타래 (#481). 타래는 유저 × 작품당 하나, 메모가 1개 이상일 때만 있다
CREATE TABLE `reading_threads` (
  `reading_thread_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `works_id` bigint NOT NULL,
  `is_public` bit(1) NOT NULL,
  PRIMARY KEY (`reading_thread_id`),
  UNIQUE KEY `uk_reading_thread_user_works` (`user_id`,`works_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `reading_thread_memos` (
  `reading_thread_memo_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `reading_thread_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `episode` int NOT NULL,
  `content` varchar(500) NOT NULL,
  PRIMARY KEY (`reading_thread_memo_id`),
  UNIQUE KEY `uk_reading_thread_memo_thread_episode` (`reading_thread_id`,`episode`),
  KEY `idx_reading_thread_memo_user_thread` (`user_id`,`reading_thread_id`,`created_at`),
  CONSTRAINT `fk_reading_thread_memo_thread` FOREIGN KEY (`reading_thread_id`) REFERENCES `reading_threads` (`reading_thread_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `reading_thread_memo_likes` (
  `reading_thread_memo_like_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `reading_thread_memo_id` bigint NOT NULL,
  PRIMARY KEY (`reading_thread_memo_like_id`),
  UNIQUE KEY `uk_reading_thread_memo_like_user_memo` (`user_id`,`reading_thread_memo_id`),
  KEY `idx_reading_thread_memo_like_memo` (`reading_thread_memo_id`),
  CONSTRAINT `fk_reading_thread_memo_like_memo` FOREIGN KEY (`reading_thread_memo_id`) REFERENCES `reading_thread_memos` (`reading_thread_memo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
