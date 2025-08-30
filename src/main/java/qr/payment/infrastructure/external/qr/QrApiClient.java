package qr.payment.infrastructure.external.qr;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import qr.payment.infrastructure.external.qr.dto.request.OrderInquiryRequest;
import qr.payment.infrastructure.external.qr.dto.response.OrderInquiryResponse;

@FeignClient(
        name = "qrApiClient",
        url = "${mock-oon.base-url}"
)
public interface QrApiClient {
    /**
     * QR 데이터를 이용해 주문 정보를 조회하고 QR의 유효성을 검증합니다.
     * @param request QR 데이터가 포함된 요청 DTO
     * @return 검증 결과와 주문 정보가 포함된 응답 DTO
     */
    @PostMapping("/api/v1/mpm/order/inquiry")
    OrderInquiryResponse findMpmOrderInquiry(@RequestBody OrderInquiryRequest request);

}
