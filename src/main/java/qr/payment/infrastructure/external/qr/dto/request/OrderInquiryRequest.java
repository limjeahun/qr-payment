package qr.payment.infrastructure.external.qr.dto.request;

/**
 * 가맹점 주문조회 API 요청 정보
 * @param memberId 회원 ID
 * @param qrCode qr 코드
 */
public record OrderInquiryRequest(
        String memberId,
        String qrCode
) {

    public static OrderInquiryRequest toRequest(String memberId, String qrCode) {
        return new OrderInquiryRequest(memberId, qrCode);
    }

}
