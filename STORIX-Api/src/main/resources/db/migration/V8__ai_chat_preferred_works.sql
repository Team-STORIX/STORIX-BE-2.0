-- 온보딩에서 서재에서 고른 작품. 질문에 단서가 부족할 때 AI 가 이 작품과 비슷한 작품을 찾는다
ALTER TABLE `ai_chat_settings` ADD COLUMN `preferred_works_id` bigint DEFAULT NULL;
