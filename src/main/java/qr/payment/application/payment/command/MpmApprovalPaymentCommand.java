package qr.payment.application.payment.command;

import qr.payment.domain.payment.constants.Currency;

/**
 * 거래승인요청 Command
 * @param memberId 회원 ID
 * @param paymentId 결제 ID
 * @param orderId 주문 ID
 * @param merchantId 가맹점 ID
 * @param currency 토화
 */
public record MpmApprovalPaymentCommand(
        String memberId,
        String paymentId,
        Long orderId,
        String merchantId,
        Currency currency
) {
}
