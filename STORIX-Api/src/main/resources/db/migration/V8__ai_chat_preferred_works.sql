-- 온보딩에서 고른 서재 작품. 질문 단서가 부족할 때 AI 가 비슷한 작품을 찾는 기준
ALTER TABLE `ai_chat_settings` ADD COLUMN `preferred_works_id` bigint DEFAULT NULL;
