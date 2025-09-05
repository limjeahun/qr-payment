package qr.payment.application.payment.port.out;


import qr.payment.domain.payment.document.PaymentInfo;

import java.util.List;

public interface PaymentReadRepository {

    List<PaymentInfo> findPaymentsByMemberId(String memberId);

    PaymentInfo findPaymentsById(String approvalId);

    /**
     * 통합 결제정보 저장
     * @param paymentInfo 통합 결제정보
     */
    void save(PaymentInfo paymentInfo);
}
