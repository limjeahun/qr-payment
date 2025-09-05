package qr.payment.infrastructure.external.qr;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.application.qr.port.out.QrApiPort;
import qr.payment.infrastructure.external.qr.dto.request.OrderInquiryRequest;
import qr.payment.infrastructure.external.qr.dto.response.OrderInquiryResponse;

import java.util.Optional;

/**
 * QrApiPort 의 Feign Client 구현체
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class QrApiAdapter implements QrApiPort {

    private final QrApiClient qrApiClient;

    /**
     * QR 데이터를 이용해 주문 정보를 조회하고 QR의 유효성을 검증 API 호출
     * @param memberId 회원 ID
     * @param qrCode QR 코드
     * @return Optional<MpmQrOrder>
     */
    @Override
    public Optional<MpmQrOrder> findMpmQrOrder(String memberId, String qrCode) {
        try {
            OrderInquiryResponse response = qrApiClient.findMpmOrderInquiry(OrderInquiryRequest.toRequest(memberId, qrCode));
            log.info("OrderInquiryResponse = {}", response);
            // 응답이 없을 경우
            if (response == null) return Optional.empty();
            // 정상 응답이 아닐 경우
            if (!response.resultCode().equals("000000")) return Optional.empty();
            return Optional.of(response.toDomain());
        }catch (Exception e){
            log.error("Error calling QrApiClient findMpmOrderInquiry. memberId={}, qrCode={}", memberId, qrCode, e);
            return Optional.empty();
        }
    }
}
