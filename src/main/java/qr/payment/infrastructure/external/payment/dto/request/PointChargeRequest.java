package qr.payment.infrastructure.external.payment.dto.request;

import java.math.BigDecimal;

public record PointChargeRequest(
        String memberId,
        String accountNo,
        BigDecimal chargePoint
) {

    /**
     * 포인트 충전 요청 정보 생성
     * @param memberId 회원 ID
     * @param accountNo 계좌 정보
     * @param chargePoint 충전 포인트
     * @return PointChargeRequest
     */
    public static PointChargeRequest of(String memberId, String accountNo, BigDecimal chargePoint) {
        return new PointChargeRequest(
                memberId,
                accountNo,
                chargePoint
        );
    }

}
