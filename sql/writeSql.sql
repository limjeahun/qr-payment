-- 결제 테이블 (Command Side) - 결제 요청 및 처리 정보를 저장

-- MPM QR 스캔 시 QR 정보를 저장하는 테이블
CREATE TABLE QR_INFORMATION (
                                transaction_id VARCHAR(50) PRIMARY KEY COMMENT '거래 ID (기본 키)',
                                member_id VARCHAR(36) NOT NULL COMMENT '회원 고유 ID',
                                scheme VARCHAR(20) NOT NULL COMMENT 'cnpc와 같은 스킴',
                                domain VARCHAR(255) NOT NULL COMMENT '도메인 주소 (arqr.clr.com)',
                                merchant_id VARCHAR(50) NOT NULL COMMENT '가맹점 ID',
                                transaction_type VARCHAR(10) NOT NULL COMMENT '거래 유형 (예: DC, CC)',
                                sequence_number VARCHAR(10) COMMENT '거래 순번',
                                amount DECIMAL(15, 2) NOT NULL COMMENT '거래 금액 (숫자 값)',
                                currency CHAR(3) NOT NULL COMMENT '통화 코드 (예: CNY)',
                                service_area VARCHAR(10) COMMENT '서비스 지역 코드',
                                service_id VARCHAR(30) COMMENT '서비스 ID',
                                serial_number VARCHAR(20) COMMENT '시리얼 번호',
                                security_code VARCHAR(255) COMMENT '보안 코드 (해시 또는 암호화된 값)',
                                payment_type VARCHAR(4) COMMENT 'QR 결제 유형(MPM:0117,CPM:0116)',
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '생성 시각',
                                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정 시각',
                                INDEX idx_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT 'QR 정보 테이블 (자연 키 사용)';

-- MPM QR 스캔 시 가맹점주문내역 정보를 저장하는 테이블
CREATE TABLE `mpm_qr_order` (
  `order_id` BIGINT COMMENT '주문 고유 ID',
  `member_id` VARCHAR(36) NOT NULL COMMENT '회원 고유 ID',
  `merchant_id` VARCHAR(50) NOT NULL COMMENT '가맹점 ID',
  `order_name` VARCHAR(255) NOT NULL COMMENT '주문명 (예: 아메리카노 외 2건)',
  `amount` DECIMAL(18, 2) NOT NULL COMMENT '주문 금액',
  `currency` CHAR(3) NOT NULL COMMENT '통화 코드',
  `order_status` VARCHAR(20) NOT NULL COMMENT '주문 상태 (PENDING, EXPIRED, CANCELED)',
  `merchant_qr_type` VARCHAR(10) COMMENT 'MPM QR 유형(STATIC:00,DYNAMIC:01)',
  `is_valid` VARCHAR(1) COMMENT 'QR 검증 결과',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성 일시',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정 일시',
  PRIMARY KEY (`order_id`),
  INDEX `idx_member_id` (`member_id`),
  INDEX `idx_merchant_id` (`merchant_id`)
) COMMENT 'MPM QR 결제 주문 정보';

-- MPM 예비거래의 전체 흐름을 기록하고 상태를 관리하는 테이블
CREATE TABLE `mpm_pre_payment` (
    `payment_id` VARCHAR(50) NOT NULL COMMENT '결제 ID',
    `member_id` VARCHAR(50) NOT NULL COMMENT '회원 식별번호',
    `order_id` BIGINT NOT NULL COMMENT '주문 고유 ID',
    `merchant_id` VARCHAR(50) NOT NULL COMMENT '가맹점 ID',
    `currency` CHAR(3) NOT NULL COMMENT '통화 코드',
    `amount` DECIMAL(18, 2) NOT NULL COMMENT '주문 금액',
    `external_amount` DECIMAL(18, 2) NOT NULL COMMENT '외부업체 정산 금액',
    `internal_amount` DECIMAL(18, 2) NOT NULL COMMENT '내부 정산 금액',
    `external_fee` DECIMAL(10,4) NOT NULL COMMENT '외부업체 결제 수수료',
    `internal_fee` DECIMAL(10,4) NOT NULL COMMENT '주문 금액 내부 결제 수수료',
    `payment_status` VARCHAR(20) NOT NULL COMMENT '거래 상태 (REQUESTED, FAILED)',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성 시간',
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정 시간',
    PRIMARY KEY (`payment_id`, `member_id`, `order_id`, `merchant_id`, `currency`),
    INDEX `idx_mpm_pre_transaction_member_id` (`member_id`),
    INDEX `idx_mpm_pre_transaction_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'MPM 예비거래 정보';

-- api log 저장 테이블
CREATE TABLE `api_log` (
    `trace_id` VARCHAR(50) NOT NULL COMMENT '요청 추적을 위한 ID (MSA 환경에서 유용)',
    `api_name` VARCHAR(100) NOT NULL COMMENT '호출 API 이름',
    `http_method` VARCHAR(10) NOT NULL COMMENT 'HTTP 메소드 (GET, POST, PUT 등)',
    `request_url` VARCHAR(255) NOT NULL COMMENT '요청 URL',
    `request_timestamp` DATETIME(6) NOT NULL COMMENT 'API 요청 시작 시간',
    `response_timestamp` DATETIME(6) NULL COMMENT 'API 응답 수신 시간',
    `duration_ms` INT NULL COMMENT '응답 소요 시간 (ms)',
    `http_status_code` INT NULL COMMENT 'HTTP 응답 상태 코드 (예: 200, 404, 500)',
    `request_body` JSON NULL COMMENT '요청 전문',
    `response_body` JSON NULL COMMENT '응답 전문',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '로그 생성 시간',
    PRIMARY KEY (`trace_id`),
    INDEX `idx_api_log_created_at` (`created_at`)
) COMMENT 'API 통신 기본 로그';

-- QR 해외 결제 시 수수료 정책 관리 테이블
CREATE TABLE qr_payment_fees (
                                 id           BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 bank_code    VARCHAR(20) NOT NULL,    -- 은행 코드 (예: BCOM, KB)
                                 fee_type     VARCHAR(10) NOT NULL,    -- FIXED: 고정, RATE: 비율, MIXED: 혼합
                                 fee_value    DECIMAL(10,4) NOT NULL,  -- 수수료 금액 또는 비율, 혼합 시 금액(%) 또는 하한 등 저장
                                 currency     VARCHAR(10) NOT NULL,    -- 적용 통화 (예: KRW, USD, CNY)
                                 apply_from   DATE NOT NULL,           -- 정책 적용 시작일
                                 apply_to     DATE DEFAULT NULL,       -- 정책 적용 종료일, NULL 가능
                                 notes        TEXT                     -- 비고/특이사항
);

INSERT INTO qr_payment_fees
(bank_code, fee_type, fee_value, currency, apply_from, apply_to, notes)
VALUES
    ('BCOM', 'RATE', 0.0250, 'CNY', '2025-01-01', NULL, '해외 QR결제 건별 2.5% 수수료'),
    ('KB', 'RATE', 0.0230, 'KRW', '2025-01-01', NULL, '해외 QR결제 건별 2.3% 수수료');


-- 승인 거래 테이블
CREATE TABLE `mpm_approval_payment` (
    `approval_id` VARCHAR(50) NOT NULL COMMENT '승인 ID (PK)',
    `payment_id` VARCHAR(50) NOT NULL COMMENT '예비거래 ID',
    `member_id` VARCHAR(50) NOT NULL COMMENT '회원 식별번호',
    `final_krw_amount` DECIMAL(18, 2) NOT NULL COMMENT '최종 결제 원화 금액',
    `currency` CHAR(3) NOT NULL COMMENT '통화 코드',
    `amount` DECIMAL(18, 2) NOT NULL COMMENT '주문 금액',
    `external_amount` DECIMAL(18, 2) NOT NULL COMMENT '외부업체 정산 금액',
    `internal_amount` DECIMAL(18, 2) NOT NULL COMMENT '내부 정산 금액',
    `external_fee` DECIMAL(10,4) NOT NULL COMMENT '외부업체 결제 수수료',
    `internal_fee` DECIMAL(10,4) NOT NULL COMMENT '주문 금액 내부 결제 수수료',
    `approval_status` VARCHAR(20) NOT NULL COMMENT '승인 상태 (SUCCEEDED, FAILED, CANCELED)',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성 시간',
    PRIMARY KEY (`approval_id`),
    INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'MPM 승인거래 정보';
