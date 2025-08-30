package qr.payment.infrastructure.persistence.repository.write.qr;

import org.springframework.data.jpa.repository.JpaRepository;
import qr.payment.domain.qr.entity.MpmQrOrder;

import java.util.Optional;

public interface MpmQrOrderJpaRepository extends JpaRepository<MpmQrOrder, Long> {
    Optional<MpmQrOrder> findByOrderIdAndMemberIdAndMerchantId(Long id, String memberId, String merchantId);
}
