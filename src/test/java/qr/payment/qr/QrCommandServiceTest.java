package qr.payment.qr;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import qr.payment.application.qr.QrCommandService;
import qr.payment.application.qr.command.ScanQrCommand;
import qr.payment.application.qr.dto.QrScanResult;
import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.domain.qr.constants.OrderStatus;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;
import qr.payment.domain.qr.port.QrApiPort;
import qr.payment.domain.qr.repository.QrRepository;
import qr.payment.domain.qr.service.QrDomainService;
import qr.payment.presentation.common.exception.BusinessException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * QrCommandService의 비즈니스 로직 테스트
 */
@ExtendWith(MockitoExtension.class)
class QrCommandServiceTest {
    @InjectMocks
    private QrCommandService qrCommandService;

    @Mock
    private QrDomainService qrDomainService;

    @BeforeEach
    void setUp() {
        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
        threadPoolTaskExecutor.setCorePoolSize(1);
        threadPoolTaskExecutor.setMaxPoolSize(3);
        threadPoolTaskExecutor.setQueueCapacity(10); // 큐를 사용하지 않아 즉시 실행되거나 거부되도록 설정
        threadPoolTaskExecutor.setThreadNamePrefix("test-executor-");
        threadPoolTaskExecutor.initialize();

        //qrCommandService = new QrCommandService(qrDomainService, threadPoolTaskExecutor);
    }

    @Test
    @DisplayName("QR 스캔 성공: QR 정보와 주문 정보가 정상적으로 저장되고 결과를 반환")
    void scan_Success() {
        // given
        String qrCodeStr = "cnpc://arqr.clr.com/1/DC?id=1&am=CNY100.00&sa=02&si=Z1&sn=S1&sc=SEC";
        ScanQrCommand command = ScanQrCommand.fromQrCode("W000252746", qrCodeStr);

        MpmQrOrder mockMpmQrOrder = MpmQrOrder.builder()
                .orderId(1L)
                .amount(new BigDecimal("100.00"))
                .merchantId("1")
                .merchantQrType(MerchantQrType.DYNAMIC)
                .orderStatus(OrderStatus.PENDING)
                .isValid(true)
                .build();

        //QrInformation qrInformation = QrInformation.createFromScanQrCommand(command);

        // Mockito를 사용한 행동 정의:
        // qrApiPort.findMpmQrOrder가 어떤 인자와 함께 호출되든, mockMpmQrOrder를 담은 Optional을 반환하도록 설정
        //given(qrApiPort.findMpmQrOrder(any(), any())).willReturn(Optional.of(mockMpmQrOrder));

        // when
        QrScanResult result = qrCommandService.scan(command);
        // then
        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(1L);
        assertThat(result.amount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(result.isPayable()).isTrue();
        assertThat(result.merchantId()).isEqualTo("1");

        // Mockito를 사용한 행위 검증:
        // qrRepository.save 메서드가 2번 호출되었는지 검증합니다.
        // (한 번은 QrInformation, 다른 한 번은 MpmQrOrder 저장)
        //verify(qrRepository).save(any(QrInformation.class));
        //verify(qrRepository).save(any(MpmQrOrder.class));
        // qrApiPort.findMpmQrOrder 메서드가 정확히 1번 호출되었는지 검증합니다.
        //verify(qrApiPort, times(1)).findMpmQrOrder(any(), any());

    }

    @Test
    @DisplayName("QR 스캔 실패: 외부 API에서 주문 정보를 찾을 수 없으면 BusinessException이 발생")
    void scan_OrderNotFound_ThrowsBusinessException() {
        // given
        String qrCodeStr = "cnpc://arqr.clr.com/1/DC?id=1&am=CNY100.00&sa=02&si=Z1&sn=S1&sc=SEC";
        ScanQrCommand command = ScanQrCommand.fromQrCode("member123", qrCodeStr);

        // qrApiPort가 비어있는 Optional을 반환하도록 설정 (주문 정보 없음)
        //given(qrApiPort.findMpmQrOrder(any(), any())).willReturn(Optional.empty());

        // when & then
        // 서비스 실행 시 BusinessException이 발생하는지 검증
        Exception ex = assertThrows(Exception.class, () -> {
            qrCommandService.scan(command);
        });

        assertTrue(
                ex instanceof BusinessException || ex instanceof IllegalArgumentException,
                "예외는 BusinessException 또는 IllegalArgumentException 이어야 합니다."
        );

    }




}
