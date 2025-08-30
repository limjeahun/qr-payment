package qr.payment.infrastructure.external.payment.dto.request;

import java.math.BigDecimal;

public record PointDeductRequest(
        String memberId,
        BigDecimal deductPoint
) {

    /**
     * 포인트 결제 요청 데이터 생성
     * @param memberId 회원 ID
     * @param deductPoint 사용 포인트
     */
    public static PointDeductRequest of(String memberId, BigDecimal deductPoint) {
        return new PointDeductRequest(
                memberId,
                deductPoint
        );
    }

}
