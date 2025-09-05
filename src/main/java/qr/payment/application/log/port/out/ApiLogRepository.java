package qr.payment.application.log.port.out;

import qr.payment.domain.log.entity.ApiLog;

/**
 * API LOG 처리 interface
 */
public interface ApiLogRepository {
    /**
     * API 통신 정보 저장
     * @param apiLog API 통신 정보
     */
    void save(ApiLog apiLog);
}
