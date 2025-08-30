package qr.payment.infrastructure.persistence.repository.write.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.payment.entity.MpmPrePaymentId;

public interface MpmPrePaymentJpaRepository extends JpaRepository<MpmPrePayment, MpmPrePaymentId> {

}
