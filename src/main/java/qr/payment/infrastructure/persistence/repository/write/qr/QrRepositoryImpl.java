package qr.payment.infrastructure.persistence.repository.write.qr;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;
import qr.payment.application.qr.port.out.QrRepository;
import qr.payment.presentation.common.exception.BusinessException;

@Repository
@RequiredArgsConstructor
public class QrRepositoryImpl implements QrRepository {
    private final QrJpaRepository qrJpaRepository;
    private final MpmQrOrderJpaRepository mpmQrOrderJpaRepository;

    /**
     * QR 정보 저장
     * @param qr QrInformation 객체
     */
    @Override
    public void save(QrInformation qr) {
        qrJpaRepository.save(qr);
    }

    /**
     * MPM 가맹점주문내역 정보 저장
     * @param order 가맹점주문내역 정보
     */
    @Override
    public void save(MpmQrOrder order) {
        if (mpmQrOrderJpaRepository.existsById(order.getOrderId())) {
            throw new BusinessException("이미 검증된 가맹점 주문정보가 존재합니다.");
        }
        mpmQrOrderJpaRepository.save(order);
    }

    @Override
    public boolean existsByTransactionId(String transactionId) {
        return qrJpaRepository.existsById(transactionId);
    }

    @Override
    public MpmQrOrder findById(Long id, String memberId, String merchantId) {
        return mpmQrOrderJpaRepository.findByOrderIdAndMemberIdAndMerchantId(id, memberId, merchantId)
                .orElseThrow(()-> new IllegalArgumentException("존재하지 않은 결제정보 입니다."));
    }
}
