package qr.payment.domain.payment.repository;


import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.payment.entity.MpmPrePaymentId;
import qr.payment.domain.payment.entity.QrPaymentFees;

import java.util.List;

public interface PaymentRepository {

    /**
     * 현재 날짜를 기준으로 유효한 수수료를 조회
     * @param currency 결제 통화
     * @return List<QrPaymentFees>
     */
    List<QrPaymentFees> loadActiveFees(Currency currency);

    /**
     * 예비거래 정보 조회
     * @param id 예비거래 ID
     * @return MpmPrePayment
     */
    MpmPrePayment findMpmPrePaymentById(MpmPrePaymentId id);

    /**
     * MPM 예비거래 정보 저장
     * @param mpmPrePayment MPM 예비거래 정보
     */
    void save(MpmPrePayment mpmPrePayment);

    /**
     * MPM 거래승인 요청 생성
     * @param mpmApprovalPayment MPM 거래승인 요청 정보
     */
    void save(MpmApprovalPayment mpmApprovalPayment);

}
