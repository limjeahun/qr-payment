package qr.payment.presentation.qr.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import qr.payment.application.qr.command.ScanQrCommand;

/**
 * MPM QR 검증 요청 객체
 */
public record QrScanRequest(
        @Schema(description = "회원식별번호", example = "W000252746")
        @NotEmpty(message = "회원식별번호가 존재하지 않습니다.")
        String memberId,

        @Schema(description = "QR 코드", example = "cnpc://arqr.clr.com/10002000300040005000602/DC?id=20180101ABCD00002222&am=CNY200.00&sa=02&si=Z1000000000001&sn=4000300011&sc=bJMNhV3WPyVz84GL0hVgu2pu%2BzcKZQ0ER7ACVOjVFaYtbZfKTax4bQ0GU1aTLMtChw6JRI7jTZSlbnkWk9pk3g%3D")
        @NotEmpty(message = "QR 코드가 존재하지 않습니다.")
        String qrCode
) {
    /**
     * MPM QR 검증 요청 데이터를 QR 검증이 완료 된 객체로 뱐환
     * @return QR 검증이 완료 된 객체
     */
    public ScanQrCommand toCommand() {
        return ScanQrCommand.fromQrCode(memberId, qrCode);
    }
}
