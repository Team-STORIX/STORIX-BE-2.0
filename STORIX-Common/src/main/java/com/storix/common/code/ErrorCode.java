package com.storix.common.code;

import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Getter
@ToString
public enum ErrorCode {

    // Common Error
    FORBIDDEN(HttpStatus.FORBIDDEN, "COMMON_ERROR_003", "접근이 금지되었습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_ERROR_005", "(내부) 서버 내부 오류가 발생했습니다."),
    INVALID_REQUEST(HttpStatus.UNPROCESSABLE_ENTITY, "COMMON_ERROR_006", "요청값이 올바르지 않습니다."),
    DATA_INTEGRITY_VIOLATION_REQUEST(HttpStatus.CONFLICT, "COMMON_ERROR_007", "DB 데이터 무결성 조건 위반입니다. 백엔드에게 연락주세요."),
    INVALID_JSON_REQUEST(HttpStatus.BAD_REQUEST, "COMMON_ERROR_008", "요청 JSON 형식이 잘못되었습니다. 백엔드에게 문의주세요."),
    UNHANDLED_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_ERROR_009", "(내부) 핸들링하지 않은 에러입니다. 백엔드에게 연락주세요."),
    ENDPOINT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON_ERROR_010", "존재하지 않는 경로입니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "COMMON_ERROR_011", "지원하지 않는 요청 메서드입니다."),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "COMMON_ERROR_012", "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요."),

    // Token error
    TOKEN_NOT_EXIST(HttpStatus.UNAUTHORIZED, "TOKEN_ERROR_001", "인가가 필요한 경로로 토큰이 전달되지 않았습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "TOKEN_ERROR_002", "잘못된 토큰입니다."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "TOKEN_ERROR_003", "토큰이 만료되었습니다. 토큰을 재 발급 해주세요."),
    REFRESH_TOKEN_EXPIRED(HttpStatus.FORBIDDEN, "TOKEN_ERROR_004", "토큰이 만료되었습니다. 재로그인 해주세요."),
    ONBOARDING_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "TOKEN_ERROR_005", "온보딩 토큰이 만료되었습니다. 소셜 로그인 재시도 해주세요."),
    INVALID_INTERNAL_API_KEY(HttpStatus.UNAUTHORIZED, "TOKEN_ERROR_006", "내부 API 키가 없거나 올바르지 않습니다."),
    REFRESH_TOKEN_NOT_EXIST(HttpStatus.UNAUTHORIZED, "COOKIE_ERROR_001", "쿠키가 만료되었거나 저장되지 않았습니다. 로그인 해주세요."),

    // Auth error
    DUPLICATE_USER_SIGN(HttpStatus.BAD_REQUEST, "SIGNUP_ERROR_001", "중복 가입 요청입니다."),
    ONBOARDING_INVALID_WORKS(HttpStatus.BAD_REQUEST, "SIGNUP_ERROR_002", "서버 DB에 적재된 온보딩 작품 리스트와 관심 작품 리스트 정보가 다릅니다."),
    INVALID_USER_LOGOUT(HttpStatus.BAD_REQUEST, "LOGOUT_ERROR_001", "이미 로그아웃 처리가 되었거나, 다른 소셜 계정에 대한 로그아웃 요청입니다."),
    INVALID_USER_WITHDRAW(HttpStatus.BAD_REQUEST, "WITHDRAW_ERROR_001", "이미 탈퇴 처리된 사용자입니다."),
    ONBOARDING_DUPLICATE_NICKNAME(HttpStatus.BAD_REQUEST, "NICKNAME_ERROR_001", "이미 사용 중인 닉네임입니다."),
    PROFILE_DUPLICATE_NICKNAME(HttpStatus.BAD_REQUEST, "NICKNAME_ERROR_002", "이미 사용 중인 닉네임입니다."),
    PROFILE_FORBIDDEN_NICKNAME(HttpStatus.BAD_REQUEST, "NICKNAME_ERROR_003", "사용할 수 없는 닉네임입니다."),
    PROFILE_NICKNAME_BANNED_WORD(HttpStatus.BAD_REQUEST, "NICKNAME_ERROR_004", "닉네임에 금칙어가 포함되어 있습니다."),
    FORBIDDEN_APPROACH(HttpStatus.FORBIDDEN, "USER_ERROR_002", "해당 요청을 수행할 권한이 없습니다."),


    // Profile error
    PROFILE_IMAGE_NOT_EXIST(HttpStatus.BAD_REQUEST, "PROFILE_ERROR_001", "업로드한 프로필 사진의 objectKey값을 보내주세요."),
    PROFILE_SELF_REQUEST(HttpStatus.BAD_REQUEST, "PROFILE_ERROR_002", "본인 프로필은 내 프로필 API로 조회해주세요."),

    // Image error
    IMAGE_INVALID_CONTENT_TYPE(HttpStatus.BAD_REQUEST, "IMAGE_ERROR_001", "지원하지 않는 Content Type입니다."),
    IMAGE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGE_ERROR_002", "(내부) 이미지 업로드에 실패했습니다."),
    IMAGE_FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "IMAGE_ERROR_003", "업로드 가능한 파일 크기를 초과했습니다."),

    // Other Server error
    OTHER_SERVER_BAD_REQUEST(HttpStatus.BAD_GATEWAY, "FEIGN_ERROR_1", "(내부) 소셜 로그인 서버가 요청을 거부했습니다."),
    OTHER_SERVER_UNAUTHORIZED(HttpStatus.BAD_GATEWAY, "FEIGN_ERROR_2", "(내부) 소셜 로그인 서버 인증에 실패했습니다."),
    OTHER_SERVER_FORBIDDEN(HttpStatus.BAD_GATEWAY, "FEIGN_ERROR_3", "(내부) 소셜 로그인 서버가 접근을 거부했습니다."),
    OTHER_SERVER_EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "FEIGN_ERROR_4", "소셜 로그인 토큰이 만료되었습니다. 다시 로그인해주세요."),
    OTHER_SERVER_INTERNAL_SERVER_ERROR(HttpStatus.BAD_GATEWAY, "FEIGN_ERROR_6", "(내부) 소셜 로그인 서버에 오류가 발생했습니다. 잠시 후 다시 시도해주세요."),
    OAUTH_ERROR_RESPONSE_UNREADABLE(HttpStatus.BAD_GATEWAY, "FEIGN_ERROR_7", "(내부) 소셜 로그인 서버의 오류 응답을 해석하지 못했습니다."),

    // Kakao OAuth error
    KOE009(HttpStatus.BAD_REQUEST, "KAKAO_KOE009", "등록되지 않은 플랫폼에서 액세스 토큰을 요청 하는 경우."),
    KOE010(HttpStatus.BAD_REQUEST, "KAKAO_KOE101", "클라이언트 시크릿(Client secret) 기능을 사용하는 앱에서 토큰 요청 시 client_secret 값을 전달하지 않거나 정확하지 않은 값을 전달하는 경우."),
    KOE303(HttpStatus.BAD_REQUEST, "KAKAO_KOE303", "인가 코드 요청 시 사용한 redirect_uri와 액세스 토큰 요청 시 사용한 redirect_uri가 다릅니다."),
    KOE320(HttpStatus.BAD_REQUEST, "KAKAO_KOE320", "동일한 인가 코드를 두 번 이상 사용하거나, 이미 만료된 인가 코드를 사용한 경우, 혹은 인가 코드를 찾을 수 없는 경우입니다."),
    OIDC_OLD_PUBLIC_KEY_ERROR(HttpStatus.UNAUTHORIZED, "OIDC_ERROR_001", "만료된 공개키입니다. 재요청 해주세요."),
    KOE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "KAKAO_KOE_INVALID_REQUEST","잘못된 요청인 경우."),

    // Naver OAuth error
    NOE024(HttpStatus.UNAUTHORIZED, "NAVER_NOE024", "OAuth 인증에 실패했습니다."),
    NOE028(HttpStatus.UNAUTHORIZED, "NAVER_NOE028", "OAuth 인증 헤더가 없습니다."),
    NOE403(HttpStatus.FORBIDDEN, "NAVER_NOE403", "OAuth 호출 권한이 없습니다."),
    NOE404(HttpStatus.NOT_FOUND, "NAVER_NOE404", "OAuth 검색 결과가 없습니다."),
    NOE500(HttpStatus.BAD_REQUEST, "NAVER_NOE500", "네이버 데이터 베이스 오류입니다."),
    NOE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "NAVER_NOE_INVALID_REQUEST", "파라미터가 잘못되었거나 요청문이 잘못되었습니다."),
    NOE_UNAUTHORIZED_CLIENT(HttpStatus.BAD_REQUEST, "NAVER_NOE_UNAUTHORIZED_CIENT", "인증받지 않은 인증 코드로 요청했습니다."),
    NOE_UNSUPPORTED_RESPONSE_TYPE(HttpStatus.BAD_REQUEST, "NAVER_NOE_UNSUPPORTED_RESPONSE_TYPE", "정의되지 않은 반환 형식으로 요청했습니다."),
    NOE_SERVER_ERROR(HttpStatus.BAD_REQUEST, "NAVER_SERVER_ERROR", "네이버 인증 서버의 오류로 요청을 처리하지 못했습니다."),

    // Apple OAuth error
    AOE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "APPLE_AOE_INVALID_REQUEST", "Apple 요청이 잘못되었습니다."),
    AOE_INVALID_CLIENT(HttpStatus.BAD_REQUEST, "APPLE_AOE_INVALID_CLIENT", "Apple 클라이언트 인증에 실패했습니다."),
    AOE_INVALID_GRANT(HttpStatus.BAD_REQUEST, "APPLE_AOE_INVALID_GRANT", "Apple 인가 코드가 유효하지 않거나 만료되었습니다."),
    AOE_PRIVATE_KEY_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "APPLE_AOE_PRIVATE_KEY_ERROR", "(내부) Apple private key 파싱에 실패했습니다."),

    // X OAuth error
    XOE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "X_XOE_INVALID_REQUEST", "X 요청이 잘못되었습니다."),
    XOE_UNAUTHORIZED_CLIENT(HttpStatus.BAD_REQUEST, "X_XOE_UNAUTHORIZED_CLIENT", "X 클라이언트 인증에 실패했습니다."),
    XOE_INVALID_GRANT(HttpStatus.BAD_REQUEST, "X_XOE_INVALID_GRANT", "X 인가 코드가 유효하지 않거나 만료되었습니다."),

    // Slack OAuth error
    SLACK_INVALID_SIGNATURE(HttpStatus.UNAUTHORIZED, "SLACK_ERROR_002", "Slack 서명 검증에 실패했습니다."),

    // Tester Auth error
    TESTER_SIGNUP_PENDING_NOT_FOUND(HttpStatus.NOT_FOUND, "DEV_AUTH_ERROR_001", "테스터 회원가입 대기 요청을 찾을 수 없습니다."),
    TESTER_NOT_APPROVED(HttpStatus.BAD_REQUEST, "DEV_AUTH_ERROR_002", "아직 Slack 승인이 완료되지 않았습니다."),
    UNSUPPORTED_OAUTH_PROVIDER(HttpStatus.BAD_REQUEST, "DEV_AUTH_ERROR_003", "지원하지 않는 OAuth Provider입니다."),
    TESTER_IDENTIFIER_MISMATCH(HttpStatus.FORBIDDEN, "DEV_AUTH_ERROR_004", "테스터 식별자가 일치하지 않습니다."),

    // Admin Auth error
    ADMIN_SIGNUP_PENDING_NOT_FOUND(HttpStatus.NOT_FOUND, "ADMIN_AUTH_ERROR_001", "관리자 회원가입 대기 요청을 찾을 수 없습니다."),
    ADMIN_IDENTIFIER_MISMATCH(HttpStatus.FORBIDDEN, "ADMIN_AUTH_ERROR_002", "관리자 식별자가 일치하지 않습니다."),
    ADMIN_LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "ADMIN_AUTH_ERROR_003", "ID 또는 비밀번호가 올바르지 않습니다."),

    // Admin Notification error
    ADMIN_NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "ADMIN_NOTIFICATION_ERROR_001", "존재하지 않는 운영자 알림입니다."),
    ADMIN_NOTIFICATION_NOT_UPDATABLE(HttpStatus.BAD_REQUEST, "ADMIN_NOTIFICATION_ERROR_007", "발송 예정 상태에서만 수정할 수 있습니다."),
    ADMIN_NOTIFICATION_NOT_CANCELABLE(HttpStatus.BAD_REQUEST, "ADMIN_NOTIFICATION_ERROR_008", "발송 예정 상태에서만 취소할 수 있습니다."),
    ADMIN_NOTIFICATION_NOT_REBROADCASTABLE(HttpStatus.BAD_REQUEST, "ADMIN_NOTIFICATION_ERROR_009", "발송 실패 상태에서만 재발송할 수 있습니다."),
    ADMIN_NOTIFICATION_MARKETING_NIGHT_BLOCKED(HttpStatus.BAD_REQUEST, "ADMIN_NOTIFICATION_ERROR_010", "야간(21시~익일 8시)에는 마케팅 알림을 발송할 수 없습니다."),
    ADMIN_NOTIFICATION_EVENT_NO_WINNER(HttpStatus.BAD_REQUEST, "ADMIN_NOTIFICATION_ERROR_011", "당첨자를 뽑지 않는 이벤트는 당첨자 발송(EVENT_WINNERS) 대상으로 지정할 수 없습니다."),

    // Event Popup error
    EVENT_POPUP_NOT_FOUND(HttpStatus.NOT_FOUND, "EVENT_POPUP_ERROR_001", "존재하지 않는 이벤트 팝업입니다."),
    EVENT_POPUP_INVALID_DISPLAY_PERIOD(HttpStatus.BAD_REQUEST, "EVENT_POPUP_ERROR_005", "팝업 노출 종료 일시는 시작 일시 이후여야 합니다."),
    EVENT_POPUP_OVERLAPPING(HttpStatus.CONFLICT, "EVENT_POPUP_ERROR_006", "동시에 여러 팝업을 노출할 수 없습니다."),
    EVENT_POPUP_OUT_OF_EVENT_PERIOD(HttpStatus.BAD_REQUEST, "EVENT_POPUP_ERROR_009", "팝업 노출 기간은 소속 앱 이벤트 기간 안에 있어야 합니다."),
    EVENT_POPUP_APP_EVENT_IMMUTABLE(HttpStatus.CONFLICT, "EVENT_POPUP_ERROR_010", "팝업의 소속 앱 이벤트는 변경할 수 없습니다."),

    // Event Banner error
    EVENT_BANNER_NOT_FOUND(HttpStatus.NOT_FOUND, "EVENT_BANNER_ERROR_001", "존재하지 않는 이벤트 배너입니다."),
    EVENT_BANNER_INVALID_DISPLAY_PERIOD(HttpStatus.BAD_REQUEST, "EVENT_BANNER_ERROR_002", "배너 노출 종료 일시는 시작 일시 이후여야 합니다."),
    EVENT_BANNER_OVERLAPPING(HttpStatus.CONFLICT, "EVENT_BANNER_ERROR_003", "동시에 노출 가능한 배너는 최대 3개입니다."),
    EVENT_BANNER_OUT_OF_EVENT_PERIOD(HttpStatus.BAD_REQUEST, "EVENT_BANNER_ERROR_005", "배너 노출 기간은 소속 앱 이벤트 기간 안에 있어야 합니다."),
    EVENT_BANNER_APP_EVENT_IMMUTABLE(HttpStatus.CONFLICT, "EVENT_BANNER_ERROR_006", "배너의 소속 앱 이벤트는 변경할 수 없습니다."),

    // Admin App Event error
    ADMIN_APP_EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "ADMIN_APP_EVENT_ERROR_001", "존재하지 않는 앱 이벤트입니다."),
    ADMIN_APP_EVENT_INVALID_ATTENDANCE_REWARDS(HttpStatus.BAD_REQUEST, "ADMIN_APP_EVENT_ERROR_005", "출석 응모권 지급 기준은 출석일 1 이상, 응모권 0 이상이며 출석일이 늘수록 누적 응모권이 줄어들 수 없습니다."),
    ADMIN_APP_EVENT_OVERLAPPING_TYPE(HttpStatus.CONFLICT, "ADMIN_APP_EVENT_ERROR_006", "같은 종류의 이벤트를 같은 기간에 두 개 이상 진행할 수 없습니다."),
    ADMIN_APP_EVENT_INVALID_PERIOD_BOUNDARY(HttpStatus.BAD_REQUEST, "ADMIN_APP_EVENT_ERROR_007", "이벤트 종류별 기준 시각에 시작/종료 일시를 맞춰야 합니다. (출석 체크 00:00, 오늘의 스토리 카드 06:00)."),
    ADMIN_APP_EVENT_FINALIZED_NOT_MODIFIABLE(HttpStatus.CONFLICT, "ADMIN_APP_EVENT_ERROR_008", "당첨자가 확정된 이벤트는 이벤트 종류, 기간, 당첨자 추첨 여부, 출석 응모권 지급 기준을 수정할 수 없습니다."),

    // App Event error
    APP_EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "APP_EVENT_ERROR_001", "존재하지 않는 앱 이벤트입니다."),
    APP_EVENT_FORBIDDEN(HttpStatus.FORBIDDEN, "APP_EVENT_ERROR_002", "앱 이벤트를 확인할 권한이 없습니다."),
    APP_EVENT_PAYLOAD_SERIALIZATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "APP_EVENT_ERROR_003", "(내부) 앱 이벤트 payload 직렬화에 실패했습니다."),
    APP_EVENT_NO_WINNER(HttpStatus.BAD_REQUEST, "APP_EVENT_ERROR_005", "당첨자를 뽑지 않는 이벤트입니다."),
    APP_EVENT_INVALID_WINNER_COUNT(HttpStatus.BAD_REQUEST, "APP_EVENT_ERROR_006", "추첨 인원은 1명 이상이어야 합니다."),
    APP_EVENT_NOT_ENDED(HttpStatus.BAD_REQUEST, "APP_EVENT_ERROR_007", "종료된 이벤트만 당첨자를 확정할 수 있습니다. 조기 확정이 필요하면 이벤트를 먼저 강제 종료해주세요."),

    // Attendance Event error
    ATTENDANCE_EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "ATTENDANCE_EVENT_ERROR_001", "진행 중인 출석 이벤트가 없습니다."),
    ATTENDANCE_EVENT_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "ATTENDANCE_EVENT_ERROR_002", "출석 이벤트 기간이 아닙니다."),
    ATTENDANCE_ALREADY_CHECKED_IN(HttpStatus.CONFLICT, "ATTENDANCE_EVENT_ERROR_003", "오늘은 이미 출석 체크를 완료했습니다."),

    // Story Card Event error
    STORY_CARD_EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "STORY_CARD_ERROR_001", "진행 중인 오늘의 스토리 카드 이벤트가 없습니다."),
    STORY_CARD_EVENT_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "STORY_CARD_ERROR_002", "오늘의 스토리 카드 이벤트 기간이 아닙니다."),
    STORY_CARD_CONTENT_NOT_FOUND(HttpStatus.INTERNAL_SERVER_ERROR, "STORY_CARD_ERROR_003", "(내부) 오늘의 스토리 카드 콘텐츠가 등록되어 있지 않습니다."),
    STORY_CARD_DRAW_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "STORY_CARD_ERROR_004", "(내부) 오늘의 스토리 카드 저장에 실패했습니다."),

    // OIDC error

    // Notification error
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTIFICATION_ERROR_001", "알림을 찾을 수 없습니다."),
    NOTIFICATION_UNAUTHORIZED(HttpStatus.FORBIDDEN, "NOTIFICATION_ERROR_002", "다른 사용자의 알림입니다."),
    FCM_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "NOTIFICATION_ERROR_003", "(내부) FCM 푸시 전송에 실패했습니다."),
    FCM_TRANSIENT_FAILURE(HttpStatus.SERVICE_UNAVAILABLE, "NOTIFICATION_ERROR_005", "(내부) FCM 일시 오류로 재시도 대상입니다."),
    NOTIFICATION_SETTING_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTIFICATION_ERROR_004", "유저의 알림 설정이 존재하지 않습니다."),

    // PushDevice error
    PUSH_DEVICE_NOT_FOUND(HttpStatus.NOT_FOUND, "DEVICE_ERROR_001", "해당 기기 식별자로 등록된 디바이스가 없습니다."),

    // Topic Room error
    TOPIC_ROOM_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "TOPIC_ROOM_ERROR_002", "토픽룸 최대 개수는 9개입니다."),
    TOPIC_ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "TOPIC_ROOM_ERROR_003", "해당 토픽룸을 찾을 수 없습니다."),
    INVALID_TOPIC_ROOM_TITLE(HttpStatus.BAD_REQUEST, "TOPIC_ROOM_ERROR_004", "토픽룸에 금칙어가 포함되어 있습니다."), // 제목에 금칙어 포함
    ALREADY_JOINED_ROOM(HttpStatus.CONFLICT, "TOPIC_ROOM_ERROR_005", "이미 참여 중인 토픽룸입니다."),
    SELF_REPORT_ERROR(HttpStatus.BAD_REQUEST, "TOPIC_ROOM_ERROR_006", "자기 자신은 신고할 수 없습니다."),
    TOPIC_ROOM_ALREADY_EXISTS(HttpStatus.CONFLICT, "TOPIC_ROOM_ERROR_007", "이미 해당 작품에 대한 토픽룸이 존재합니다."),
    TOPIC_ROOM_USER_NOT_FOUND(HttpStatus.FORBIDDEN, "TOPIC_ROOM_ERROR_008", "해당 토픽룸에 참여하지 않은 유저입니다."),
    TODAY_TOPIC_ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "TOPIC_ROOM_ERROR_009", "오늘의 토픽룸이 없습니다."),
    DUPLICATE_TOPIC_ROOM_REPORT(HttpStatus.BAD_REQUEST, "TOPIC_ROOM_ERROR_010", "이미 신고한 사용자입니다."),
    TOPIC_ROOM_ADMIN_KEYWORD_TITLE(HttpStatus.BAD_REQUEST, "TOPIC_ROOM_ERROR_011", "사용할 수 없는 토픽룸 제목입니다."), // 제목에 관리자/운영 예약 키워드 포함

    // Search error
    SEARCH_NO_TOPIC_ROOM_FOUND(HttpStatus.NOT_FOUND, "SEARCH_ERROR_001", "검색한 키워드로 조회되는 토픽룸이 없습니다."),
    SEARCH_REINDEX_IN_PROGRESS(HttpStatus.CONFLICT, "SEARCH_ERROR_002", "검색 재색인이 이미 진행 중입니다."),
    SEARCH_REINDEX_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "SEARCH_ERROR_003", "(내부) 검색 재색인에 실패했습니다."),
    WORKS_NICKNAME_NOT_FOUND(HttpStatus.NOT_FOUND, "SEARCH_ERROR_004", "해당 작품 별칭을 찾을 수 없습니다."),
    DUPLICATE_WORKS_NICKNAME(HttpStatus.CONFLICT, "SEARCH_ERROR_005", "이미 등록된 작품 별칭입니다."),
    INVALID_WORKS_NICKNAME(HttpStatus.BAD_REQUEST, "SEARCH_ERROR_006", "별칭에는 글자나 숫자가 하나 이상 있어야 합니다."),
    WORKS_NICKNAME_CSV_PARSE_ERROR(HttpStatus.BAD_REQUEST, "SEARCH_ERROR_007", "작품 별칭 CSV 파일을 읽을 수 없습니다."),

    // Chat error
    CHAT_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "CHAT_ERROR_001", "(내부) 채팅 메시지 발행 중 서버 관리자에게 문의 바랍니다."),
    CHAT_CONNECTION_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "CHAT_ERROR_002", "(내부) Redis 연결 실패로 메시지 전송이 불가합니다. 서버 관리자에게 문의 바랍니다."),


    // Works error
    WORKS_NOT_FOUND(HttpStatus.NOT_FOUND, "WORKS_ERROR_001", "해당 작품을 찾을 수 없습니다."),
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "WORKS_ERROR_002", "해당 리뷰 정보를 찾을 수 없습니다."),
    REVIEW_UPDATE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "WORKS_ERROR_003", "리뷰 수정 요청 처리 중 문제가 발생하였습니다."),
    REVIEW_DELETE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "WORKS_ERROR_004", "리뷰 삭제 요청 처리 중 문제가 발생하였습니다."),
    DUPLICATE_REVIEW_USER_REPORT(HttpStatus.BAD_REQUEST, "WORKS_ERROR_005", "이미 신고가 완료된 리뷰입니다."),
    INVALID_REVIEW_USER_REPORT(HttpStatus.BAD_REQUEST, "WORKS_ERROR_006", "신고 정보가 올바르지 않습니다."),
    WORKS_IMPORT_IN_PROGRESS(HttpStatus.CONFLICT, "WORKS_ERROR_007", "작품 적재 · 병합이 이미 진행 중입니다."),
    WORKS_IMPORT_REQUIRED_VALUE(HttpStatus.BAD_REQUEST, "WORKS_ERROR_008", "작품 적재에 필요한 값이 비어 있습니다."),
    WORKS_IMPORT_UNKNOWN_ENUM(HttpStatus.BAD_REQUEST, "WORKS_ERROR_009", "enum 카탈로그에 없는 값입니다."),
    WORKS_MERGE_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "WORKS_ERROR_010", "작품 병합 요청이 올바르지 않습니다."),
    WORKS_MERGE_CONFLICT(HttpStatus.CONFLICT, "WORKS_ERROR_011", "합칠 수 없는 데이터가 있어 작품 병합을 거절했습니다."),
    WORKS_RENAME_CONFLICT(HttpStatus.CONFLICT, "WORKS_ERROR_012", "현재 작품명이 요청과 달라 이름 변경을 거절했습니다."),
    WORKS_PLATFORM_REMOVE_CONFLICT(HttpStatus.CONFLICT, "WORKS_ERROR_013", "플랫폼이 하나도 남지 않아 플랫폼 떼기를 거절했습니다."),

    // Favorite error
    FAVORITE_WORKS_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "FAVORITE_ERROR_001", "이미 관심 작품 해제가 되었거나, 관심 작품으로 등록한 적 없는 작품입니다."),
    FAVORITE_WORKS_DUPLICATE_REQUEST(HttpStatus.BAD_REQUEST, "FAVORITE_ERROR_003", "이미 관심 작품 등록이 된 작품입니다."),
  
    // Plus error
    PLUS_INVALID_RATING(HttpStatus.BAD_REQUEST, "PLUS_ERROR_001", "Enum 필드와 매핑할 수 없는 잘못된 평점값입니다."),
    PLUS_DUPLICATE_BOARD_UPLOAD(HttpStatus.BAD_REQUEST, "PLUS_ERROR_003", "중복 게시글 업로드 요청입니다."),
    PLUS_DUPLICATE_REVIEW_UPLOAD(HttpStatus.BAD_REQUEST, "PLUS_ERROR_004", "해당 작품에 대한 리뷰가 이미 존재합니다."),
    PLUS_WORKS_NOT_EXIST(HttpStatus.BAD_REQUEST, "PLUS_ERROR_005", "존재하지 않는 작품입니다."),
    PLUS_WORKS_ID_NOT_EXIST(HttpStatus.BAD_REQUEST, "PLUS_ERROR_006", "작품 id값을 보내주세요."),
    PLUS_IMAGE_NOT_EXIST(HttpStatus.BAD_REQUEST, "PLUS_ERROR_007", "게시물 이미지 objectKey 값이 잘못되었습니다."),

    // Feed error
    BOARD_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "BOARD_ERROR_001", "이미 삭제된 게시물이거나 정보를 찾을 수 없습니다."),
    REVIEW_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "REVIEW_ERROR_001", "이미 삭제된 리뷰이거나 정보를 찾을 수 없습니다."),
    DUPLICATE_FEED_USER_REPORT(HttpStatus.BAD_REQUEST, "FEED_ERROR_001", "이미 신고가 완료된 게시물입니다."),
    DUPLICATE_FEED_REPLY_USER_REPORT(HttpStatus.BAD_REQUEST, "FEED_ERROR_002", "이미 신고가 완료된 댓글입니다."),
    TODAY_FEED_NOT_FOUND(HttpStatus.NOT_FOUND, "FEED_ERROR_003", "오늘의 피드 게시물이 없습니다."),
    BOARD_REPLY_NOT_FOUND(HttpStatus.NOT_FOUND, "REPLY_ERROR_001", "해당 게시글에 대한 댓글 정보를 찾을 수 없습니다."),
    REPLY_DEPTH_EXCEEDED(HttpStatus.BAD_REQUEST, "REPLY_ERROR_002", "답댓글에는 답댓글을 작성할 수 없습니다."),

    // Preference error
    PREFERENCE_ALREADY_DONE_TODAY(HttpStatus.BAD_REQUEST, "PREFERENCE_ERROR_001", "취향 탐색 기능은 하루에 한 번만 가능합니다."),

    // Block error
    SELF_BLOCK_ERROR(HttpStatus.BAD_REQUEST, "BLOCK_ERROR_001", "자기 자신은 차단할 수 없습니다."),
    DUPLICATE_USER_BLOCK(HttpStatus.CONFLICT, "BLOCK_ERROR_002", "이미 차단한 사용자입니다."),
    BLOCKED_USER_CONTENT(HttpStatus.FORBIDDEN, "BLOCK_ERROR_003", "차단한 사용자의 콘텐츠에 접근할 수 없습니다."),

    // Report error
    REPORT_CASE_ALREADY_PROCESSED(HttpStatus.CONFLICT, "REPORT_ERROR_001", "이미 처리된 신고 케이스입니다."),
    INVALID_REPORT_PROCESS_REQUEST(HttpStatus.BAD_REQUEST, "REPORT_ERROR_002", "신고 처리 요청이 올바르지 않습니다."),
    UNKNOWN_REPORT_CASE(HttpStatus.NOT_FOUND, "REPORT_ERROR_003", "해당 신고 케이스를 찾을 수 없습니다."),
    INVALID_REPORT_ACTION_COMBINATION(HttpStatus.BAD_REQUEST, "REPORT_ERROR_004", "계정 정지와 계정 삭제는 동시에 적용할 수 없습니다."),

    // Suspended user error
    SUSPENDED_USER(HttpStatus.FORBIDDEN, "USER_ERROR_003", "정지된 계정입니다."),
    INVALID_ADMIN_USER_SANCTION_REQUEST(HttpStatus.BAD_REQUEST, "USER_ERROR_004", "관리자 유저 제재 요청이 올바르지 않습니다."),
    USER_NOT_SUSPENDED(HttpStatus.BAD_REQUEST, "USER_ERROR_005", "정지 상태가 아닌 유저입니다."),
    USER_ALREADY_SUSPENDED(HttpStatus.CONFLICT, "USER_ERROR_006", "이미 정지 처리된 유저입니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_ERROR_007", "계정이 유효하지 않습니다."),
    INVALID_SUSPENSION_PERIOD(HttpStatus.BAD_REQUEST, "USER_ERROR_008", "정지 만료 시각은 현재 이후여야 합니다."),

    // Terms error
    DUPLICATE_TERMS_VERSION(HttpStatus.CONFLICT, "TERMS_ERROR_001", "이미 등록된 약관 종류/버전입니다."),
    CURRENT_TERMS_NOT_FOUND(HttpStatus.NOT_FOUND, "TERMS_ERROR_002", "현재 시행 중인 약관이 없습니다. 약관 등록 여부를 확인해주세요."),

    // Banned Word error
    BANNED_WORD_NOT_FOUND(HttpStatus.NOT_FOUND, "BANNED_WORD_ERROR_001", "해당 금칙어를 찾을 수 없습니다."),
    DUPLICATE_BANNED_WORD(HttpStatus.CONFLICT, "BANNED_WORD_ERROR_002", "이미 등록된 금칙어입니다."),
    BANNED_WORD_CSV_PARSE_ERROR(HttpStatus.BAD_REQUEST, "BANNED_WORD_ERROR_003", "금칙어 CSV 파일을 읽을 수 없습니다."),

    // App version error
    INVALID_APP_VERSION_FORMAT(HttpStatus.BAD_REQUEST, "APP_VERSION_ERROR_002", "앱 버전 형식이 올바르지 않습니다."),
    BLOCKED_APP_VERSION(HttpStatus.FORBIDDEN, "APP_VERSION_ERROR_003", "지원이 중단된 앱 버전입니다. 업데이트 후 이용해 주세요."),

    // Adult verification error
    ADULT_VERIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "ADULT_VERIFICATION_ERROR_001", "서버가 발급하지 않은 본인인증 건입니다."),
    ADULT_VERIFICATION_EXPIRED_OR_REVOKED(HttpStatus.CONFLICT, "ADULT_VERIFICATION_ERROR_002", "만료되었거나 해제된 본인인증 건입니다. 인증을 처음부터 다시 진행해주세요."),
    ADULT_VERIFICATION_OWNER_MISMATCH(HttpStatus.FORBIDDEN, "ADULT_VERIFICATION_ERROR_003", "본인인증 요청자와 확정 요청자가 다릅니다."),
    ADULT_VERIFICATION_NOT_COMPLETED(HttpStatus.BAD_REQUEST, "ADULT_VERIFICATION_ERROR_004", "완료되지 않은 본인인증 건입니다. 인증창을 다시 띄워 인증을 마친 뒤 확정해주세요."),
    ADULT_VERIFICATION_MINOR(HttpStatus.FORBIDDEN, "ADULT_VERIFICATION_ERROR_005", "만 19세 미만은 이용할 수 없습니다."),
    ADULT_VERIFICATION_BIRTH_DATE_MISSING(HttpStatus.BAD_GATEWAY, "ADULT_VERIFICATION_ERROR_006", "본인인증 응답에 생년월일이 없습니다."),
    ADULT_VERIFICATION_PROVIDER_ERROR(HttpStatus.BAD_GATEWAY, "ADULT_VERIFICATION_ERROR_007", "본인인증 기관 연동 중 오류가 발생했습니다."),
    ADULT_VERIFICATION_REQUIRED(HttpStatus.FORBIDDEN, "ADULT_VERIFICATION_ERROR_008", "성인인증이 되지 않은 사용자입니다. 프로필 > 설정에서 성인인증을 완료해주세요."),
    ADULT_VERIFICATION_ALREADY_VERIFIED(HttpStatus.CONFLICT, "ADULT_VERIFICATION_ERROR_009", "이미 성인인증이 유효한 사용자입니다. 인증창을 띄우지 말고 상태를 다시 조회해주세요."),

    // AI chat error
    AI_CHAT_UNSUPPORTED_WORKS_TYPE(HttpStatus.BAD_REQUEST, "AI_CHAT_ERROR_001", "AI 작품 검색에서 고를 수 없는 작품 유형입니다. 웹툰 · 웹소설 · 단행본 중에서 골라주세요."),
    AI_CHAT_INVALID_ONBOARDING_VERSION(HttpStatus.BAD_REQUEST, "AI_CHAT_ERROR_002", "지금 온보딩 버전과 다릅니다. 진입 API 를 다시 불러 받은 onboarding.version 을 보내주세요."),
    AI_CHAT_NOT_FOUND(HttpStatus.NOT_FOUND, "AI_CHAT_ERROR_003", "AI 작품 검색 대화방이 없습니다."),
    AI_CHAT_SETTING_NOT_FOUND(HttpStatus.NOT_FOUND, "AI_CHAT_ERROR_004", "챗봇 설정이 없습니다."),
    AI_CHAT_USAGE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "AI_CHAT_ERROR_005", "오늘 AI 작품 검색을 다 썼어요. 내일 다시 이용해 주세요."),
    AI_CHAT_PREFERRED_WORKS_NOT_IN_LIBRARY(HttpStatus.BAD_REQUEST, "AI_CHAT_ERROR_006", "서재에 없는 작품입니다. 내 서재에 있는 작품에서 골라주세요."),
    AI_CHAT_ANSWER_NOT_FOUND(HttpStatus.NOT_FOUND, "AI_CHAT_ERROR_007", "내 대화에 없는 답변입니다."),
    AI_CHAT_WORKS_NOT_IN_ANSWER(HttpStatus.BAD_REQUEST, "AI_CHAT_ERROR_008", "이 답변에서 추천하지 않은 작품입니다."),
    AI_CHAT_ALREADY_REPORTED(HttpStatus.CONFLICT, "AI_CHAT_ERROR_009", "이미 신고한 답변입니다."),

    // Reading thread error
    READING_THREAD_NOT_FOUND(HttpStatus.NOT_FOUND, "READING_THREAD_ERROR_001", "읽는 타래가 없습니다."),
    READING_THREAD_FORBIDDEN(HttpStatus.FORBIDDEN, "READING_THREAD_ERROR_002", "내 읽타 메모만 고칠 수 있습니다."),
    READING_THREAD_MEMO_NOT_FOUND(HttpStatus.NOT_FOUND, "READING_THREAD_ERROR_003", "읽타 메모가 없습니다."),
    READING_THREAD_DUPLICATED_EPISODE_MEMO(HttpStatus.CONFLICT, "READING_THREAD_ERROR_005", "이미 메모를 남긴 회차입니다."),
    READING_THREAD_PRIVATE_LIBRARY(HttpStatus.FORBIDDEN, "READING_THREAD_ERROR_006", "서재를 공개하지 않은 사용자의 읽는 타래입니다."),
    READING_THREAD_PRIVATE(HttpStatus.FORBIDDEN, "READING_THREAD_ERROR_007", "비공개된 읽는 타래입니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus httpStatus, String code, String message) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }
}
