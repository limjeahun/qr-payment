package qr.payment.infrastructure.persistence.repository.write.log;

import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import qr.payment.domain.log.entity.ApiLog;
import qr.payment.application.log.port.out.ApiLogRepository;

@Repository
@RequiredArgsConstructor
public class ApiLogRepositoryImpl implements ApiLogRepository {

    private final ApiLogJpaRepository apiLogJpaRepository;

    /**
     * API 통신 정보 저장
     * @param apiLog API 통신 정보
     */
    @Override
    public void save(ApiLog apiLog) {
        if (apiLogJpaRepository.existsById(apiLog.getTraceId())) {
            throw new EntityExistsException("이미 추적 ID에 해당하는 LOG 정보가 존재합니다.");
        }
        apiLogJpaRepository.save(apiLog);
    }
}
