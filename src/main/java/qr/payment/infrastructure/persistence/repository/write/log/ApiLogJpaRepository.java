package qr.payment.infrastructure.persistence.repository.write.log;

import org.springframework.data.jpa.repository.JpaRepository;
import qr.payment.domain.log.entity.ApiLog;

public interface ApiLogJpaRepository extends JpaRepository<ApiLog, String> {
}
