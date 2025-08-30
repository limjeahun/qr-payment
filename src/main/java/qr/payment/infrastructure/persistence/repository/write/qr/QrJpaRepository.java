package qr.payment.infrastructure.persistence.repository.write.qr;

import org.springframework.data.jpa.repository.JpaRepository;
import qr.payment.domain.qr.entity.QrInformation;

public interface QrJpaRepository extends JpaRepository<QrInformation, String> {

}
