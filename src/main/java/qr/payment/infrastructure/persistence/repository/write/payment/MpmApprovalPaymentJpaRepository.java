package qr.payment.infrastructure.persistence.repository.write.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import qr.payment.domain.payment.entity.MpmApprovalPayment;

public interface MpmApprovalPaymentJpaRepository extends JpaRepository<MpmApprovalPayment, String> {

}
