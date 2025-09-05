package qr.payment.config.feign;

import feign.Request;
import feign.Response;
import feign.Util;
import lombok.RequiredArgsConstructor;

import feign.Logger;
import lombok.extern.slf4j.Slf4j;
import qr.payment.domain.log.entity.ApiLog;
import qr.payment.application.log.port.out.ApiLogRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class FeignLogger extends Logger {
    private final ApiLogRepository apiLogRepository;
    // 요청과 응답 사이의 데이터 교환을 위해 ThreadLocal 사용 -> jdk 24로 변경 시 ScopedValue 로 변경하면 안전하고 직관적으로 할 수 있음.
    private final ThreadLocal<ApiLog> logThreadLocal = new ThreadLocal<>();

    @Override
    protected void logRequest(String configKey, Level level, Request request) {
        // ApiLog 생성
        ApiLog apiLog = ApiLog.create(
                UUID.randomUUID().toString(),
                extractApiName(configKey), // api_name은 configKey에서 추출
                request.httpMethod().name(),
                request.url(),
                LocalDateTime.now(),
                request.body() != null ? new String(request.body(), StandardCharsets.UTF_8) : null
        );
        log.info("requestUrl = {}", apiLog.getRequestUrl());
        log.info("requestBody = {}", apiLog.getRequestBody());
        // 다음 단계(응답 로깅)를 위해 ThreadLocal 에 저장
        logThreadLocal.set(apiLog);
    }

    @Override
    protected Response logAndRebufferResponse(String configKey, Level logLevel, Response response, long elapsedTime) throws IOException {
        ApiLog apiLog = logThreadLocal.get();
        // 요청 로깅이 실패했거나 없는 경우, 추가 처리 없이 종료
        if (apiLog == null) return response;

        try {
            byte[] bodyData = response.body() != null ? Util.toByteArray(response.body().asInputStream()) : null;
            String responseBody = bodyData != null ? new String(bodyData, StandardCharsets.UTF_8) : null;
            log.info("responseBody = {}", responseBody);
            // API 응답 데이터 업데이트
            apiLog.updateResponse(
                    LocalDateTime.now(),
                    (int) elapsedTime,
                    response.status(),
                    responseBody
            );
            // API 로그 저장
            apiLogRepository.save(apiLog);
            // byte 배열을 담은 Response 객체를 생성하여 반환.
            if (bodyData != null) {
                return response.toBuilder().body(bodyData).build();
            }
            return response;
        } finally {
            logThreadLocal.remove();
        }
    }

    @Override
    protected void log(String s, String s1, Object... objects) {

    }

    /**
     * feign 메서드 명을 추출하여 API 명을 가져온다
     * @param configKey (예: "ClassName#methodName(params)")
     * @return String
     */
    private String extractApiName(String configKey) {
        String methodName = "";
        int hashIndex = configKey.indexOf('#');
        int parenthesisIndex = configKey.indexOf('(');
        if (hashIndex != -1 && parenthesisIndex != -1 && hashIndex < parenthesisIndex) {
            methodName = configKey.substring(hashIndex + 1, parenthesisIndex);
        }
        return MethodName.fromName(methodName).getDetail();
    }

}
