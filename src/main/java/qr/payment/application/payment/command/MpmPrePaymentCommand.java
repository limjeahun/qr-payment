package qr.payment.application.payment.command;

import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;

/**
 * 예비거래 생성 Command
 * @param memberId 회원 ID
 * @param currency 결제 통화
 * @param orderId 주문 ID
 * @param amount 결제 가격
 * @param merchantId 가맹점 ID
 */
public record MpmPrePaymentCommand(
        String memberId,
        Currency currency,
        Long orderId,
        BigDecimal amount,
        String merchantId
) {
}
