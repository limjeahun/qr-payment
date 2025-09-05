package qr.payment.application.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import qr.payment.application.payment.dto.PaymentInfoResult;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.application.payment.port.out.PaymentReadRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentQueryService {

    private final PaymentReadRepository paymentReadRepository;

    public List<PaymentInfoResult> findPaymentsByMemberId(String memberId) {

        List<PaymentInfoResult> paymentInfoResults = paymentReadRepository.findPaymentsByMemberId(memberId).stream()
                .map(PaymentInfoResult::from)
                .toList();
        log.info("paymentInfoResults = {}", paymentInfoResults);
        return paymentInfoResults;
    }

    public PaymentInfoResult findPaymentById(String approvalId) {
        PaymentInfo paymentInfo = paymentReadRepository.findPaymentsById(approvalId);
        log.info("paymentInfo = {}", paymentInfo);
        return PaymentInfoResult.from(paymentInfo);
    }

}
