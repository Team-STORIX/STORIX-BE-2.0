package com.storix.common.code;

import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Getter
@ToString
public enum SuccessCode {

    SUCCESS(HttpStatus.OK, "COMMON_SUCCESS_001", "정상적인 요청입니다."),
    CREATED(HttpStatus.CREATED, "COMMON_SUCCESS_002", "정상적으로 생성되었습니다."),

    // Notification success
    NOTIFICATION_LOAD_SUCCESS(HttpStatus.OK, "NOTI2001", "알림 목록을 성공적으로 조회했습니다."),
    NOTIFICATION_COUNT_SUCCESS(HttpStatus.OK, "NOTI2002", "안 읽은 알림 개수를 성공적으로 조회했습니다."),
    NOTIFICATION_READ_SUCCESS(HttpStatus.OK, "NOTI2003", "알림을 읽음 처리했습니다."),
    NOTIFICATION_READ_ALL_SUCCESS(HttpStatus.OK, "NOTI2004", "모든 알림을 읽음 처리했습니다."),
    NOTIFICATION_PREFERENCE_LOAD_SUCCESS(HttpStatus.OK, "NOTI2006", "알림 설정을 성공적으로 조회했습니다."),
    NOTIFICATION_PREFERENCE_UPDATE_SUCCESS(HttpStatus.OK, "NOTI2007", "알림 설정이 변경되었습니다."),
    NOTIFICATION_TEST_PUSH_SUCCESS(HttpStatus.OK, "NOTI2008", "테스트 푸시 알림 전송에 성공했습니다."),
    NOTIFICATION_MARKETING_CONSENT_UPDATE_SUCCESS(HttpStatus.OK, "NOTI2009", "마케팅 알림 동의 상태가 변경되었습니다."),
    NOTIFICATION_BADGE_COUNT_SUCCESS(HttpStatus.OK, "NOTI2010", "앱 아이콘 배지 개수를 성공적으로 조회했습니다."),

    // Event success
    ADMIN_NOTIFICATION_CREATE_SUCCESS(HttpStatus.CREATED, "ADMIN_NOTIFICATION_SUCCESS_001", "운영자 알림 생성에 성공했습니다."),
    ADMIN_NOTIFICATION_LOAD_SUCCESS(HttpStatus.OK, "ADMIN_NOTIFICATION_SUCCESS_002", "운영자 알림 조회에 성공했습니다."),
    ADMIN_NOTIFICATION_UPDATE_SUCCESS(HttpStatus.OK, "ADMIN_NOTIFICATION_SUCCESS_003", "운영자 알림 수정에 성공했습니다."),
    ADMIN_NOTIFICATION_CANCEL_SUCCESS(HttpStatus.OK, "ADMIN_NOTIFICATION_SUCCESS_004", "운영자 알림 취소에 성공했습니다."),
    ADMIN_NOTIFICATION_BROADCAST_SUCCESS(HttpStatus.OK, "ADMIN_NOTIFICATION_SUCCESS_005", "운영자 알림 발송 요청에 성공했습니다."),
    EVENT_POPUP_CREATE_SUCCESS(HttpStatus.CREATED, "EVENT_POPUP_SUCCESS_001", "이벤트 팝업 생성에 성공했습니다."),
    EVENT_POPUP_LOAD_SUCCESS(HttpStatus.OK, "EVENT_POPUP_SUCCESS_002", "이벤트 팝업 조회에 성공했습니다."),
    EVENT_POPUP_UPDATE_SUCCESS(HttpStatus.OK, "EVENT_POPUP_SUCCESS_003", "이벤트 팝업 수정에 성공했습니다."),
    EVENT_POPUP_CANCEL_SUCCESS(HttpStatus.OK, "EVENT_POPUP_SUCCESS_004", "이벤트 팝업 종료에 성공했습니다."),
    ADMIN_APP_EVENT_CREATE_SUCCESS(HttpStatus.CREATED, "ADMIN_APP_EVENT_SUCCESS_001", "앱 이벤트 생성에 성공했습니다."),
    ADMIN_APP_EVENT_LOAD_SUCCESS(HttpStatus.OK, "ADMIN_APP_EVENT_SUCCESS_002", "앱 이벤트 조회에 성공했습니다."),
    ADMIN_APP_EVENT_UPDATE_SUCCESS(HttpStatus.OK, "ADMIN_APP_EVENT_SUCCESS_003", "앱 이벤트 수정에 성공했습니다."),
    ADMIN_APP_EVENT_CANCEL_SUCCESS(HttpStatus.OK, "ADMIN_APP_EVENT_SUCCESS_004", "앱 이벤트 종료에 성공했습니다."),
    APP_EVENT_WINNER_DRAW_SUCCESS(HttpStatus.OK, "ADMIN_APP_EVENT_SUCCESS_005", "앱 이벤트 당첨자 확정에 성공했습니다."),
    EVENT_BANNER_CREATE_SUCCESS(HttpStatus.CREATED, "EVENT_BANNER_SUCCESS_001", "이벤트 배너 생성에 성공했습니다."),
    EVENT_BANNER_LOAD_SUCCESS(HttpStatus.OK, "EVENT_BANNER_SUCCESS_002", "이벤트 배너 조회에 성공했습니다."),
    EVENT_BANNER_UPDATE_SUCCESS(HttpStatus.OK, "EVENT_BANNER_SUCCESS_003", "이벤트 배너 수정에 성공했습니다."),
    EVENT_BANNER_CANCEL_SUCCESS(HttpStatus.OK, "EVENT_BANNER_SUCCESS_004", "이벤트 배너 종료에 성공했습니다."),
    APP_EVENTS_LOAD_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_001", "앱 이벤트 조회에 성공했습니다."),
    APP_EVENT_ACK_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_002", "앱 이벤트 확인 처리에 성공했습니다."),
    APP_EVENT_POPUP_DISMISS_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_003", "팝업 오늘 다시 안 보기 처리에 성공했습니다."),
    APP_EVENT_POPUP_NEVER_SHOW_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_004", "팝업 다시 보지 않기 처리에 성공했습니다."),
    APP_EVENT_PAGE_LOAD_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_005", "앱 이벤트 상세 조회에 성공했습니다."),
    APP_EVENT_PAGE_MODAL_STATUS_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_006", "이벤트 페이지 안내 모달 노출 여부 조회에 성공했습니다."),
    APP_EVENT_PAGE_MODAL_CONFIRM_SUCCESS(HttpStatus.OK, "APP_EVENT_SUCCESS_007", "이벤트 페이지 안내 모달 확인 처리에 성공했습니다."),
    ATTENDANCE_EVENT_LOAD_SUCCESS(HttpStatus.OK, "ATTENDANCE_EVENT_SUCCESS_001", "출석 이벤트 현황 조회에 성공했습니다."),
    ATTENDANCE_EVENT_CHECK_IN_SUCCESS(HttpStatus.OK, "ATTENDANCE_EVENT_SUCCESS_002", "출석 체크에 성공했습니다."),
    ATTENDANCE_EVENT_WINNERS_LOAD_SUCCESS(HttpStatus.OK, "ATTENDANCE_EVENT_SUCCESS_004", "출석 이벤트 당첨자 조회에 성공했습니다."),
    STORY_CARD_LOAD_SUCCESS(HttpStatus.OK, "STORY_CARD_SUCCESS_001", "오늘의 스토리 카드 현황 조회에 성공했습니다."),
    STORY_CARD_DRAW_SUCCESS(HttpStatus.OK, "STORY_CARD_SUCCESS_002", "오늘의 스토리 카드 뽑기에 성공했습니다."),

    // PushDevice success
    DEVICE_SYNC_SUCCESS(HttpStatus.OK, "DEVICE2001", "디바이스 동기화에 성공했습니다."),
    DEVICE_UNREGISTER_SUCCESS(HttpStatus.OK, "DEVICE2002", "디바이스 해제에 성공했습니다."),
    DEVICE_TOKEN_REFRESH_SUCCESS(HttpStatus.OK, "DEVICE2003", "FCM 토큰 갱신에 성공했습니다."),

    // Auth success
    OAUTH_LOGIN_SUCCESS(HttpStatus.OK, "OAUTH_SUCCESS_001", "소셜 로그인에 성공했습니다."),
    OAUTH_PRE_LOGIN_SUCCESS(HttpStatus.OK, "OAUTH_SUCCESS_002", "소셜 로그인에 성공했습니다. 회원가입이 필요합니다."),
    AUTH_NICKNAME_SUCCESS(HttpStatus.OK, "NICKNAME_SUCCESS_001", "사용 가능한 닉네임입니다."),
    AUTH_SIGNUP_SUCCESS(HttpStatus.CREATED, "AUTH_SUCCESS_001", "유저 정보 등록이 완료되었습니다."),
    AUTH_LOGOUT_SUCCESS(HttpStatus.OK, "AUTH_SUCCESS_002", "로그아웃에 성공했습니다."),
    AUTH_REISSUE_ACCESSTOKEN_SUCCESS(HttpStatus.CREATED, "AUTH_SUCCESS_003", "엑세스 토큰 재발급에 성공했습니다."),
    AUTH_WITHDRAW_SUCCESS(HttpStatus.OK, "AUTH_SUCCESS_006", "회원 탈퇴에 성공했습니다."),

    // Tester Auth success
    TESTER_SIGNUP_PENDING_SUCCESS(HttpStatus.OK, "DEV_AUTH_SUCCESS_001", "테스터 회원가입 요청이 Slack으로 전송되었습니다. 승인을 기다려주세요."),
    TESTER_SIGNUP_APPROVED_SUCCESS(HttpStatus.CREATED, "DEV_AUTH_SUCCESS_002", "테스터 회원가입이 승인되었습니다."),
    TESTER_LOGIN_SUCCESS(HttpStatus.OK, "DEV_AUTH_SUCCESS_003", "테스터 로그인에 성공했습니다."),

    // Admin Auth success
    ADMIN_SIGNUP_PENDING_SUCCESS(HttpStatus.OK, "ADMIN_AUTH_SUCCESS_001", "관리자 회원가입 요청이 Slack으로 전송되었습니다. 승인을 기다려주세요."),
    ADMIN_SIGNUP_APPROVED_SUCCESS(HttpStatus.CREATED, "ADMIN_AUTH_SUCCESS_002", "관리자 회원가입이 승인되었습니다."),
    ADMIN_LOGIN_SUCCESS(HttpStatus.OK, "ADMIN_AUTH_SUCCESS_003", "관리자 로그인에 성공했습니다."),
    ADMIN_PROFILE_LOAD_SUCCESS(HttpStatus.OK, "ADMIN_AUTH_SUCCESS_004", "관리자 프로필 조회에 성공했습니다."),
    ONBOARDING_WORKS_LIST_LOAD_SUCCESS(HttpStatus.OK, "ONBOARDING_SUCCESS_001", "온보딩 작품 리스트 조회에 성공했습니다."),

    // Home success
    HOME_TODAY_FEED_LOAD_SUCCESS(HttpStatus.OK, "HOME_SUCCESS_001", "오늘의 피드 조회에 성공했습니다."),

    // Profile success
    PROFILE_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_001", "유저 정보 조회에 성공했습니다."),
    PROFILE_NICKNAME_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_002", "변경 가능한 닉네임입니다."),
    PROFILE_UPDATE_NICKNAME_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_003", "닉네임 변경에 성공했습니다."),
    PROFILE_UPDATE_DESCRIPTION_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_004", "한 줄 소개 변경에 성공했습니다."),
    PROFILE_UPDATE_IMAGE_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_005", "프로필 이미지 변경에 성공했습니다."),
    PROFILE_FAVORITE_WORKS_LIST_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_007", "프로필 관심 작품 리스트 조회에 성공했습니다."),
    PROFILE_MY_BOARDS_LIST_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_008", "프로필 내 활동 게시글 리스트 조회에 성공했습니다."),
    PROFILE_MY_BOARDS_REPLY_LIST_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_009", "프로필 내 활동 댓글 리스트 조회에 성공했습니다."),
    PROFILE_MY_BOARDS_LIKE_LIST_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_010", "프로필 내 활동 좋아요 리스트 조회에 성공했습니다."),
    PROFILE_RATING_DISTRIBUTION_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_011", "프로필 리뷰 별점 분포 조회에 성공했습니다."),
    PROFILE_FAVORITE_HASHTAGS_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_012", "프로필 선호 해시태그 조회에 성공했습니다."),
    PROFILE_GENRE_STATS_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_013", "프로필 선호 장르 통계 조회에 성공했습니다."),
    PROFILE_MY_BOARDS_BOOKMARK_LIST_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_014", "프로필 내 활동 북마크 리스트 조회에 성공했습니다."),
    PROFILE_LIBRARY_VISIBILITY_UPDATE_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_015", "서재 공개 여부 변경에 성공했습니다."),
    PROFILE_OTHER_USER_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_016", "타 사용자 프로필 조회에 성공했습니다."),
    PROFILE_OTHER_USER_LIBRARY_LOAD_SUCCESS(HttpStatus.OK, "PROFILE_SUCCESS_017", "타 사용자 서재 조회에 성공했습니다."),

    // Image success
    IMAGE_ISSUE_PRESIGNED_URL_SUCCESS(HttpStatus.OK, "IMAGE_SUCCESS_001", "이미지를 업로드할 Presigned Url 발급에 성공했습니다."),
    IMAGE_UPLOAD_SUCCESS(HttpStatus.OK, "IMAGE_SUCCESS_002", "이미지 업로드에 성공했습니다."),

    // Plus success
    PLUS_BOARD_UPLOAD_SUCCESS(HttpStatus.CREATED, "PLUS_SUCCESS_001", "게시물 등록에 성공했습니다."),
    PLUS_REVIEW_UPLOAD_SUCCESS(HttpStatus.CREATED,"PLUS_SUCCESS_002", "리뷰 등록에 성공했습니다."),
    PLUS_WORKS_LOAD_SUCCESS(HttpStatus.OK, "PLUS_SUCCESS_003", "작품 정보 조회에 성공했습니다."),
    PLUS_REVIEW_CHECK_SUCCESS(HttpStatus.OK, "PLUS_SUCCESS_004", "리뷰 작성이 가능합니다."),

    // Works success
    WORKS_DETAIL_MY_REVIEW_LOAD_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_001", "내 리뷰 조회에 성공했습니다."),
    WORKS_DETAIL_OTHER_REVIEW_LOAD_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_002", "다른 유저 리뷰 조회에 성공했습니다."),
    WORKS_DETAIL_REVIEW_DETAIL_LOAD_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_003", "리뷰 단건 조회에 성공했습니다."),
    WORKS_DETAIL_REVIEW_LIKE_SUCCESS(HttpStatus.CREATED, "WORKS_DETAIL_SUCCESS_004", "리뷰 좋아요 토글링에 성공했습니다."),
    WORKS_DETAIL_REVIEW_UPDATE_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_005", "내 리뷰 수정에 성공했습니다."),
    WORKS_DETAIL_REVIEW_DELETE_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_006", "내 리뷰 삭제에 성공했습니다."),
    WORKS_DETAIL_REVIEW_REPORT_SUCCESS(HttpStatus.OK, "WORKS_DETAIL_SUCCESS_007", "리뷰 신고에 성공했습니다."),

    // Feed success
    FEED_ALL_READER_BOARD_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_001", "관심 작품 피드 전체 게시글 조회에 성공했습니다."),
    FEED_WORKS_READER_BOARD_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_002", "관심 작품 피드 게시글 리스트 조회에 성공했습니다."),
    FEED_READER_BOARD_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_003", "관심 작품 피드 게시글 단건 조회에 성공했습니다."),
    FEED_READER_BOARD_LIKE_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_004", "관심 작품 피드 게시글 좋아요 토글링에 성공했습니다."),
    FEED_READER_BOARD_REPLY_UPLOAD_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_005", "관심 작품 피드 게시글 댓글 등록에 성공했습니다."),
    FEED_READER_BOARD_REPLY_LIKE_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_006", "관심 작품 피드 게시글 댓글 좋아요 토글링에 성공했습니다."),
    FEED_READER_BOARD_DELETE_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_007", "관심 작품 피드 내 게시물 삭제에 성공했습니다."),
    FEED_READER_BOARD_REPORT_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_008", "관심 작품 피드 게시글 신고에 성공했습니다."),
    FEED_READER_BOARD_REPLY_DELETE_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_009", "관심 작품 피드 내 댓글 삭제에 성공했습니다."),
    FEED_READER_BOARD_REPLY_REPORT_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_010", "관심 작품 피드 댓글 신고에 성공했습니다."),
    FEED_READER_BOARD_CHILD_REPLY_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_012", "관심 작품 피드 답댓글 조회에 성공했습니다."),
    FEED_FAVORITE_WORKS_INFO_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_011", "관심 작품 피드 리스트 조회에 성공했습니다."),
    FEED_READER_BOARD_BOOKMARK_SUCCESS(HttpStatus.CREATED, "FEED_SUCCESS_013", "관심 작품 피드 게시글 북마크에 성공했습니다."),
    FEED_READER_BOARD_UNBOOKMARK_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_014", "관심 작품 피드 게시글 북마크 해제에 성공했습니다."),
    FEED_READER_BOARD_SEARCH_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_015", "피드 게시글 검색에 성공했습니다."),
    FEED_RECENT_LOAD_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_016", "피드 최근 검색어 조회에 성공했습니다."),
    FEED_RECENT_REMOVE_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_017", "피드 최근 검색어 삭제에 성공했습니다."),
    FEED_RECENT_REMOVE_ALL_SUCCESS(HttpStatus.OK, "FEED_SUCCESS_018", "피드 최근 검색어 전체 삭제에 성공했습니다."),

    // Favorite success
    FAVORITE_WORKS_LOAD_SUCCESS(HttpStatus.OK, "FAVORITE_SUCCESS_001", "관심 작품 등록 여부 조회에 성공했습니다."),
    FAVORITE_WORKS_ADD_SUCCESS(HttpStatus.CREATED, "FAVORITE_SUCCESS_002", "관심 작품 등록에 성공했습니다."),
    FAVORITE_WORKS_DELETE_SUCCESS(HttpStatus.OK, "FAVORITE_SUCCESS_003", "관심 작품 등록 해제에 성공했습니다."),

    // Library success
    LIBRARY_WORKS_LOAD_SUCCESS(HttpStatus.OK, "LIBRARY_SUCCESS_001", "서재 정보 조회에 성공했습니다."),
    LIBRARY_SEARCH_SUCCESS(HttpStatus.OK, "LIBRARY_SUCCESS_002", "서재 내 검색에 성공했습니다."),
    LIBRARY_RECENT_LOAD_SUCCESS(HttpStatus.OK, "LIBRARY_SUCCESS_003", "서재 최근 검색어 조회에 성공했습니다."),
    LIBRARY_RECENT_REMOVE_SUCCESS(HttpStatus.OK, "LIBRARY_SUCCESS_004", "서재 최근 검색어 삭제에 성공했습니다."),

    // Block success
    USER_BLOCK_SUCCESS(HttpStatus.CREATED, "BLOCK_SUCCESS_001", "사용자 차단에 성공했습니다."),
    USER_UNBLOCK_SUCCESS(HttpStatus.OK, "BLOCK_SUCCESS_002", "사용자 차단 해제에 성공했습니다."),

    // App version success
    APP_VERSION_CHECK_SUCCESS(HttpStatus.OK, "APP_VERSION_SUCCESS_001", "앱 버전 확인에 성공했습니다."),

    // Adult verification success
    ADULT_VERIFICATION_READY_SUCCESS(HttpStatus.CREATED, "ADULT_VERIFICATION_SUCCESS_001", "본인인증 요청 발급에 성공했습니다."),
    ADULT_VERIFICATION_CONFIRM_SUCCESS(HttpStatus.OK, "ADULT_VERIFICATION_SUCCESS_002", "성인인증에 성공했습니다."),
    ADULT_VERIFICATION_STATUS_LOAD_SUCCESS(HttpStatus.OK, "ADULT_VERIFICATION_SUCCESS_003", "성인인증 상태 조회에 성공했습니다."),
    ADULT_VERIFICATION_RESET_SUCCESS(HttpStatus.OK, "ADULT_VERIFICATION_SUCCESS_004", "성인인증 이력 삭제에 성공했습니다."),

    // AI chat
    AI_CHAT_ENTRY_LOAD_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_001", "AI 작품 검색 진입 정보를 조회했습니다."),
    AI_CHAT_RESET_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_002", "AI 작품 검색 대화 기록과 설정을 지웠습니다."),
    AI_CHAT_SETTING_LOAD_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_003", "챗봇 설정을 조회했습니다."),
    AI_CHAT_SETTING_SAVE_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_004", "챗봇 설정을 저장했습니다."),
    AI_CHAT_MESSAGES_LOAD_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_005", "지난 대화를 조회했습니다."),
    AI_CHAT_FEEDBACK_SAVE_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_006", "결과 피드백을 저장했습니다."),
    AI_CHAT_FEEDBACK_DELETE_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_007", "결과 피드백을 취소했습니다."),
    AI_CHAT_REPORT_SUCCESS(HttpStatus.OK, "AI_CHAT_SUCCESS_008", "답변을 신고했습니다."),

    // Reading thread
    READING_THREAD_LOAD_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_001", "읽는 타래를 조회했습니다."),
    READING_THREAD_MEMOS_LOAD_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_002", "읽타 메모 목록을 조회했습니다."),
    READING_THREAD_MEMO_CREATE_SUCCESS(HttpStatus.CREATED, "READING_THREAD_SUCCESS_003", "읽타 메모를 등록했습니다."),
    READING_THREAD_MEMO_UPDATE_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_004", "읽타 메모를 수정했습니다."),
    READING_THREAD_MEMO_DELETE_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_005", "읽타 메모를 삭제했습니다."),
    READING_THREAD_MEMO_LIKE_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_006", "읽타 메모 좋아요를 바꿨습니다."),
    READING_THREAD_VISIBILITY_SUCCESS(HttpStatus.OK, "READING_THREAD_SUCCESS_007", "읽는 타래 공개 여부를 바꿨습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;

    SuccessCode(HttpStatus httpStatus, String code, String message) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }
}
