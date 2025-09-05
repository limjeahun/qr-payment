package qr.payment.application.qr.port.out;

import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;

/**
 * QR 처리 interface
 */
public interface QrRepository {
    /**
     * QR 정보 저장
     * @param qr QrInformation 객체
     */
    void save(QrInformation qr);

    /**
     * MPM 가맹점주문내역 정보 저장
     * @param order 가맹점주문내역 정보
     */
    void save(MpmQrOrder order);

    /**
     * transactionId 중복 체크
     * @param transactionId 거래 ID
     * @return 중복 여부
     */
    boolean existsByTransactionId(String transactionId);

    /**
     * MPM 가맹점주문내역 정보 조회
     * @param id 주문 아이디
     * @param memberId 회원 아이디
     * @param merchantId 가맹점 아이디
     * @return MpmQrOrder
     */
    MpmQrOrder findById(Long id, String memberId, String merchantId);

}
