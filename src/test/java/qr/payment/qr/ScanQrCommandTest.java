package qr.payment.qr;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import qr.payment.application.qr.command.ScanQrCommand;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScanQrCommand의 QR 코드 파싱 로직을 테스트하는 단위 테스트 클래스입니다.
 * 외부 의존성이 없으므로 순수한 JUnit과 Assertions API만 사용합니다.
 */
class ScanQrCommandTest {


    @Test
    @DisplayName("정상적인 QR 코드를 성공적으로 파싱한다")
    void fromQrCode_Success() {
        // given (주어진 상황)
        String memberId = "W000252746";
        String qrCode = "cnpc://arqr.clr.com/10002000300040005000602/DC?id=20180101ABCD00002222&am=CNY200.00&sa=02&si=Z1000000000001&sn=4000300011&sc=bJMNhV3WPyVz84GL0hVgu2pu%2BzcKZQ0ER7ACVOjVFaYtbZfKTax4bQ0GU1aTLMtChw6JRI7jTZSlbnkWk9pk3g%3D";

        // when (무엇을 할 때)
        ScanQrCommand command = ScanQrCommand.fromQrCode(memberId, qrCode);

        // then (결과)
        assertNotNull(command);
        assertEquals(memberId, command.memberId());
        assertEquals("cnpc", command.scheme());
        assertEquals("arqr.clr.com", command.domain());
        assertEquals("10002000300040005000602", command.merchantId());
        assertEquals("DC", command.transactionType());
        assertEquals("20180101ABCD00002222", command.transactionId());
        assertEquals("2222", command.sequenceNumber());
        assertEquals("CNY", command.currency());
        assertEquals(new BigDecimal("200.00"), command.amountValue());
        assertEquals("Z1000000000001", command.serviceId());
        assertEquals(qrCode, command.qrCode());
    }

    @Test
    @DisplayName("잘못된 형식의 QR 코드를 파싱하면 IllegalArgumentException이 발생한다")
    void fromQrCode_InvalidFormat_ThrowsException() {
        // given (주어진 상황)
        String memberId = "W000252746";
        String invalidQrCode = "qr-code";

        // when & then (예외 발생을 검증)
        // fromQrCode 메서드를 실행했을 때, IllegalArgumentException이 발생하는지 확인
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            ScanQrCommand.fromQrCode(memberId, invalidQrCode);
        });

        // 예외 메시지가 예상과 같은지 검증
        assertEquals("잘못된 QR 코드 입니다.", exception.getMessage());
    }

}
