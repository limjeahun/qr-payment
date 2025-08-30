package qr.payment.domain.qr.value;

import qr.payment.application.qr.command.ScanQrCommand;

import java.math.BigDecimal;

/**
 * QR 스캔 정보 value
 * @param memberId 회원 ID
 * @param scheme QR 스키마
 * @param domain QR 도메인
 * @param merchantId 가맹점 ID
 * @param transactionType 거래 유형
 * @param transactionId   거래 ID
 * @param sequenceNumber  거래 순번
 * @param amount 통화 + 가격
 * @param currency 통화
 * @param amountValue 가격
 * @param serviceArea 서비스 지역
 * @param serviceId 서비스 ID
 * @param serialNumber 시리얼 번호
 * @param securityCode 보안 코드
 * @param qrCode QR 코드
 */
public record QrScanSpec(
        String memberId,         // W000252746
        String scheme,           // cnpc
        String domain,           // arqr.clr.com
        String merchantId,       // 10002000300040005000602
        String transactionType,  // DC (Debit Card)
        String transactionId,    // 20180101ABCD0000
        String sequenceNumber,   // 2222
        String amount,           // CNY200.00
        String currency,         // CNY
        BigDecimal amountValue,  // 200.00
        String serviceArea,      // 02
        String serviceId,        // Z1000000000001
        String serialNumber,     // 400030011
        String securityCode,     // bJMNhV3WPyVz84GL0hVg...
        String qrCode
) {
    public static QrScanSpec from(ScanQrCommand command) {
        return new QrScanSpec(
                command.memberId(),
                command.scheme(),
                command.domain(),
                command.merchantId(),
                command.transactionType(),
                command.transactionId(),
                command.sequenceNumber(),
                command.amount(),
                command.currency(),
                command.amountValue(),
                command.serviceArea(),
                command.serviceId(),
                command.serialNumber(),
                command.securityCode(),
                command.qrCode()
        );
    }

}
