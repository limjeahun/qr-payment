package qr.payment.qr;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import qr.payment.application.qr.QrCommandService;
import qr.payment.application.qr.dto.QrScanResult;
import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.presentation.qr.controller.QrController;
import qr.payment.presentation.qr.request.QrScanRequest;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QrController.class)
class QrControllerTest {
    @Autowired
    private MockMvc mockMvc; // 웹 API를 서블릿 컨테이너 구동 없이 테스트하기 위한 객체

    @Autowired
    private ObjectMapper objectMapper; // Java 객체를 JSON 문자열로 변환하기 위해 사용

    @MockBean // Spring 컨테이너에 진짜 QrCommandService 대신 가짜(Mock) 객체를 등록
    private QrCommandService qrCommandService;

    @Test
    @DisplayName("POST /api/v1/payments/qr/verification - 성공적으로 QR 검증을 요청")
    void qrVerification_Success() throws Exception {
        // given
        QrScanRequest request = new QrScanRequest("W000252746", "cnpc://arqr.clr.com/10002000300040005000602/DC?id=20180101ABCD00002222&am=CNY200.00&sa=02&si=Z1000000000001&sn=4000300011&sc=bJMNhV3WPyVz84GL0hVgu2pu%2BzcKZQ0ER7ACVOjVFaYtbZfKTax4bQ0GU1aTLMtChw6JRI7jTZSlbnkWk9pk3g%3D");
        String requestJson = objectMapper.writeValueAsString(request);

        QrScanResult serviceResult = new QrScanResult(
                "W000252746",
                "CNY",
                123L,
                new BigDecimal("200.00"),
                MerchantQrType.DYNAMIC,
                true,
                "merchant-id-1"
        );
        // 컨트롤러가 호출할 서비스의 scan 메서드가 어떤 인자를 받든 serviceResult를 반환하도록 설정
        given(qrCommandService.scan(any())).willReturn(serviceResult);
        // when
        // /api/v1/payments/qr/verification 경로로 POST 요청을 보냅니다.
        ResultActions actions = mockMvc.perform(post("/api/v1/payments/qr/verification")
                .contentType(MediaType.APPLICATION_JSON) // 요청 본문의 타입
                .content(requestJson)); // 요청 본문 데이터
        // then (결과는 이래야 한다)
        actions
                .andExpect(status().is2xxSuccessful()) // HTTP 상태 코드가 201 Created 인지 검증
                .andExpect(jsonPath("$.data.memberId").value("W000252746")) // 응답 JSON 의 필드 검증
                .andExpect(jsonPath("$.data.currency").value("CNY"))
                .andExpect(jsonPath("$.data.orderId").value(123L))
                .andExpect(jsonPath("$.data.qrType").value(MerchantQrType.DYNAMIC.name()))
                .andExpect(jsonPath("$.data.isPayable").value(true))
                .andDo(print()); // 요청/응답 전체 내용 출력
    }

    @Test
    @DisplayName("POST /api/v1/payments/qr/verification - 요청 데이터가 유효하지 않으면 실패(400) 응답을 받는다")
    void qrVerification_Fail_InvalidRequest() throws Exception {
        // given
        // memberId가 비어있는 잘못된 요청
        QrScanRequest invalidRequest = new QrScanRequest("", "a-qr-code");
        String requestJson = objectMapper.writeValueAsString(invalidRequest);
        // when
        ResultActions actions = mockMvc.perform(post("/api/v1/payments/qr/verification")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson));
        // then
        actions
                .andExpect(status().isBadRequest()) // HTTP 상태 코드가 400 Bad Request인지 검증
                .andDo(print());
    }

}
