package qr.payment.infrastructure.persistence.repository.read.payment;

import org.springframework.data.repository.CrudRepository;
import qr.payment.domain.payment.document.PaymentInfo;

import java.util.List;

public interface PaymentInfoReadRepository extends CrudRepository<PaymentInfo, String> {
    List<PaymentInfo> findByMemberIdOrderByCreatedAtDesc(String memberId);
}
