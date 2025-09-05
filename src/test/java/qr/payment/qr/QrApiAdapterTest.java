package qr.payment.qr;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.application.qr.port.out.QrApiPort;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * QrApiAdapter 의 단위 테스트.
 * 외부 API(Feign Client) 테스트
 */
@SpringBootTest
class QrApiAdapterTest {
    @Autowired
    private QrApiPort qrApiPort; // Mock 이 아닌 실제 Adapter Bean 을 주입

    @Test
    @DisplayName("실행 중인 Mockoon 서버와 실제 HTTP 통신을 통해 주문 정보를 성공적으로 조회한다")
    void findMpmQrOrder_withRealHttpCall_to_Mockoon_Success() {
        // given
        // API 응답에 대한 설정(stubbing)은 실행 전 Mockoon UI에서 직접 완료
        String memberId = "test-member";
        String qrCode = "cnpc://arqr.clr.com/10002000300040005000602/DC?id=20180101ABCD00002222&am=CNY200.00&sa=02&si=Z1000000000001&sn=4000300011&sc=bJMNhV3WPyVz84GL0hVgu2pu%2BzcKZQ0ER7ACVOjVFaYtbZfKTax4bQ0GU1aTLMtChw6JRI7jTZSlbnkWk9pk3g%3D";

        // when
        // 실제 QrApiAdapter의 메서드를 호출하면, FeignClient가 Mockoon으로 HTTP 요청을 보냅니다.
        Optional<MpmQrOrder> result = qrApiPort.findMpmQrOrder(memberId, qrCode);

        // then
        assertThat(result).isPresent();
        MpmQrOrder order = result.get();
        assertThat(order).isNotNull();
        assertThat(order.getOrderId())
                .isNotNull()
                .isInstanceOf(Long.class)
                .isPositive();
        assertThat(order.getAmount())
                .isNotNull()
                .isInstanceOf(BigDecimal.class)
                .isNotNegative();
        assertThat(order.getMerchantId())
                .isNotNull()
                .isInstanceOf(String.class)
                .isNotBlank()
                .hasSize(22);
        assertThat(order.getIsValid())
                .isNotNull()
                .isInstanceOf(Boolean.class);
    }

}
