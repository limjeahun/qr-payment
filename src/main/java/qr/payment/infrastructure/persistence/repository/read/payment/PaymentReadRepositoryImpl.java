package qr.payment.infrastructure.persistence.repository.read.payment;

import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.application.payment.port.out.PaymentReadRepository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PaymentReadRepositoryImpl implements PaymentReadRepository {

    private final PaymentInfoReadRepository paymentInfoReadRepository;

    @Override
    public List<PaymentInfo> findPaymentsByMemberId(String memberId) {
        return paymentInfoReadRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }

    @Override
    public PaymentInfo findPaymentsById(String approvalId) {
        return paymentInfoReadRepository.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않은 결제정보 입니다."));
    }

    /**
     * 통합 결제정보 저장
     * @param paymentInfo 통합 결제정보
     */
    @Override
    public void save(PaymentInfo paymentInfo) {
        if(paymentInfoReadRepository.existsById(paymentInfo.getApprovalId())) {
            throw new EntityExistsException("동일한 통합 결제정보가 존재 합니다.");
        }
        paymentInfoReadRepository.save(paymentInfo);
    }
}
