package qr.payment.application.payment.dto;

import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.document.PaymentInfo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentInfoResult(
        String approvalId,
        String paymentId,
        Long orderId,
        String memberId,
        String merchantId,
        String orderName,
        BigDecimal finalKrwAmount,
        BigDecimal amount,
        Currency currency,
        BigDecimal externalFee,
        BigDecimal internalFee,
        ApprovalStatus approvalStatus,
        LocalDateTime createdAt
) {

    public static PaymentInfoResult from(PaymentInfo paymentInfo) {
        return new PaymentInfoResult(
                paymentInfo.getApprovalId(),
                paymentInfo.getPaymentId(),
                paymentInfo.getOrderId(),
                paymentInfo.getMemberId(),
                paymentInfo.getMerchantId(),
                paymentInfo.getOrderName(),
                paymentInfo.getFinalKrwAmount(),
                paymentInfo.getAmount(),
                paymentInfo.getCurrency(),
                paymentInfo.getExternalFee(),
                paymentInfo.getInternalFee(),
                paymentInfo.getApprovalStatus(),
                paymentInfo.getCreatedAt()
        );
    }
}
