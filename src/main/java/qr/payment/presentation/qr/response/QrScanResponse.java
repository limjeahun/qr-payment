package qr.payment.presentation.qr.response;

import io.swagger.v3.oas.annotations.media.Schema;
import qr.payment.application.qr.dto.QrScanResult;
import qr.payment.domain.qr.constants.MerchantQrType;

import java.math.BigDecimal;

public record QrScanResponse(
        @Schema(description = "회원식별번호", type = "String", example = "W000252746")
        String memberId,

        @Schema(description = "통화 코드", type = "String", example = "CNY")
        String currency,

        @Schema(description = "주문 번호", type = "Long")
        Long orderId,

        @Schema(description = "거래 가격", type = "BigDecimal")
        BigDecimal amount,

        @Schema(description = "가맹점 QR 코드 유형", type = "String")
        MerchantQrType qrType,

        @Schema(description = "결제 가능 유무", type = "boolean")
        boolean isPayable,

        @Schema(description = "가맹점 ID", type = "String")
        String merchantId
) {
    /**
     * QR 생성 처리 결과를 QR 검증 응답 객체로 생성
     * @param result QR 생성 처리 결과
     * @return QR 검증 응답 객체
     */
    public static QrScanResponse from(QrScanResult result) {
        return new QrScanResponse(
                result.memberId(),
                result.currency(),
                result.orderId(),
                result.amount(),
                result.qrType(),
                result.isPayable(),
                result.merchantId()
        );
    }
}
