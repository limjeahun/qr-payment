package qr.payment.infrastructure.external.payment;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.infrastructure.external.payment.dto.request.PointChargeRequest;
import qr.payment.infrastructure.external.payment.dto.request.PointDeductRequest;
import qr.payment.infrastructure.external.payment.dto.response.AssetInfoResponse;
import qr.payment.infrastructure.external.payment.dto.response.PointChargeResponse;
import qr.payment.infrastructure.external.payment.dto.response.PointDeductResponse;

@FeignClient(
        name = "assetApiClient",
        url = "${mock-oon.base-url}"
)
public interface AssetApiClient {
    /**
     * 자산 정보 조회
     * @param memberId 회원 ID
     * @param currency 결제 통화
     * @return AssetInfoResponse
     */
    @GetMapping("/api/v1/asset-info")
    AssetInfoResponse findAssetInfo(@RequestParam("memberId") String memberId, @RequestParam("currency") Currency currency);

    /**
     * 포인트 자동충전
     * @param request 포인트 자동충전 요청 정보
     * @return PointChargeResponse
     */
    @PostMapping("/api/v1/point/charge")
    PointChargeResponse chargePoint(@RequestBody PointChargeRequest request);

    /**
     * 포인트 차감
     * @param request 포인트 차감 요청 정보
     * @return PointDeductResponse
     */
    @PostMapping("/api/v1/point/deduct")
    PointDeductResponse deductPoint(@RequestBody PointDeductRequest request);

}
