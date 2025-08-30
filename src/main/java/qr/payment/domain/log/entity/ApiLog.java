package qr.payment.domain.log.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * API 통신 로그 Entity
 */
@Entity
@Table(name = "api_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA는 기본 생성자가 필요합니다.
public class ApiLog {
    @Id
    @Column(name = "trace_id", nullable = false, length = 50)
    private String traceId;

    @Column(name = "api_name", nullable = false, length = 100)
    private String apiName;

    @Column(name = "http_method", nullable = false, length = 10)
    private String httpMethod;

    @Column(name = "request_url", nullable = false, length = 255)
    private String requestUrl;

    @Column(name = "request_timestamp", nullable = false)
    private LocalDateTime requestTimestamp;

    @Column(name = "response_timestamp")
    private LocalDateTime responseTimestamp;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    @Column(name = "request_body", columnDefinition = "json")
    private String requestBody;

    @Column(name = "response_body", columnDefinition = "json")
    private String responseBody;

    @CreationTimestamp // Entity가 생성될 때의 시간을 자동으로 기록합니다.
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * API 통신 로그 객체 생성
     * @param traceId 추적 ID
     * @param apiName API 명
     * @param httpMethod HTTP 메소드
     * @param requestUrl 요청 URL
     * @param requestTimestamp API 요청 시작 시간
     * @param requestBody 요청 전문
     * @return ApiLog
     */
    public static ApiLog create(String traceId, String apiName, String httpMethod, String requestUrl, LocalDateTime requestTimestamp, String requestBody) {
        ApiLog apiLog = new ApiLog();
        apiLog.traceId = traceId;
        apiLog.apiName = apiName;
        apiLog.httpMethod = httpMethod;
        apiLog.requestUrl = requestUrl;
        apiLog.requestTimestamp = requestTimestamp;
        apiLog.requestBody = requestBody;
        return apiLog;
    }

    /**
     * API 통신 응답 정보 UPDATE
     * @param responseTimestamp API 응답 수신 시간
     * @param durationMs 응답 소요 시간 
     * @param httpStatusCode HTTP 응답 상태 코드
     * @param responseBody 응답 전문
     */
    public void updateResponse(LocalDateTime responseTimestamp, Integer durationMs, Integer httpStatusCode, String responseBody ) {
        this.responseTimestamp = responseTimestamp;
        this.durationMs = durationMs;
        this.httpStatusCode = httpStatusCode;
        this.responseBody = responseBody;
    }
}
