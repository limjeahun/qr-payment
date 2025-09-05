package qr.payment.qr;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.domain.qr.constants.OrderStatus;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.application.qr.port.out.QrApiPort;
import qr.payment.application.qr.port.out.QrRepository;
import qr.payment.presentation.qr.request.QrScanRequest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * QR 결제 전체 흐름에 대한 통합 테스트.
 */
@SpringBootTest // 스프링 부트 애플리케이션 전체를 테스트하기 위한 어노테이션
@AutoConfigureMockMvc // MockMvc를 DI 받아 컨트롤러 테스트를 수행하기 위함
@Transactional // 각 테스트 후 데이터베이스 변경 사항을 롤백하여 테스트 격리성 보장
class QrPaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // API 요청을 보내기 위한 객체

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private QrRepository qrRepository; // DB 상태를 직접 검증하기 위해 주입받음

    @MockBean // 외부 시스템 연동 부분만 Mocking 처리
    private QrApiPort qrApiPort;

    @Test
    @DisplayName("QR 인증 통합 테스트: API 요청부터 DB 저장까지 전체 흐름을 성공적으로 수행한다")
    void qrVerificationIntegration_Success() throws Exception {
        // given (주어진 상황)
        // 1. API 요청 데이터 준비
        String memberId = "W000252746";
        String qrCode = "cnpc://arqr.clr.com/10002000300040005000602/DC?id=20180101ABCD00002222&am=CNY200.00&sa=02&si=Z1000000000001&sn=4000300011&sc=SEC";
        QrScanRequest request = new QrScanRequest(memberId, qrCode);

        // 2. 외부 API Mocking 설정
        MpmQrOrder mockMpmQrOrder = MpmQrOrder.builder()
                .orderId(999L) // 테스트에서 사용할 주문 ID
                .merchantId("10002000300040005000602")
                .amount(new BigDecimal("200.00"))
                .merchantQrType(MerchantQrType.DYNAMIC)
                .orderStatus(OrderStatus.PENDING)
                .isValid(true)
                .build();
        given(qrApiPort.findMpmQrOrder(any(), any())).willReturn(Optional.of(mockMpmQrOrder));

        // when (무엇을 할 때)
        // 3. API 실행
        ResultActions actions = mockMvc.perform(post("/api/v1/payments/qr/verification")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // then (결과는 이래야 한다)
        // 4. API 응답 검증
        actions.andExpect(status().isCreated()) // 201 응답 확인
                .andExpect(jsonPath("$.data.orderId").value(999L))
                .andExpect(jsonPath("$.data.isPayable").value(true))
                .andDo(print());

        // 5. 데이터베이스 상태 직접 검증 (통합 테스트의 핵심)
        MpmQrOrder savedOrder = qrRepository.findById(999L, memberId, "10002000300040005000602");
        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getAmount()).isEqualByComparingTo("200.00");
        assertThat(savedOrder.getMerchantQrType()).isEqualTo(MerchantQrType.DYNAMIC);

    }

    @Test
    @DisplayName("동일한 QR 인증 요청을 두 번 보내면, 첫 번째는 성공(201)하고 두 번째는 실패(500)한다")
    void qrVerificationIntegration_Fail_WhenDuplicateScan() throws Exception {
        // given
        String memberId = "W000252746";
        String qrCode = "cnpc://arqr.clr.com/1/DC?id=TX_DUPLICATE&am=CNY100.00&sa=02&si=Z1&sn=S1&sc=SEC";
        QrScanRequest request = new QrScanRequest(memberId, qrCode);

        MpmQrOrder mockMpmQrOrder = MpmQrOrder.builder()
                .orderId(100L)
                .merchantId("1")
                .amount(new BigDecimal("100.00"))
                .isValid(true)
                .build();
        given(qrApiPort.findMpmQrOrder(any(), any())).willReturn(Optional.of(mockMpmQrOrder));

        // when & then
        // 1. 첫 번째 요청은 성공해야 한다.
        mockMvc.perform(post("/api/v1/payments/qr/verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // 2. 동일한 데이터로 두 번째 요청을 보내면 실패해야 한다.
        // QrCommandService에서 EntityExistsException을 별도로 처리하지 않으면 500 Internal Server Error가 발생합니다.
        // 만약 @ExceptionHandler로 409 Conflict 등을 반환하도록 설정했다면, 그에 맞게 status를 수정해야 합니다.
        mockMvc.perform(post("/api/v1/payments/qr/verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }


}
