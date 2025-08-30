package qr.payment.infrastructure.persistence.repository.write.payment;

import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.payment.entity.MpmPrePaymentId;
import qr.payment.domain.payment.entity.QrPaymentFees;
import qr.payment.domain.payment.repository.PaymentRepository;
import qr.payment.infrastructure.persistence.repository.read.payment.PaymentInfoReadRepository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PaymentRepositoryImpl implements PaymentRepository {

    private final QrPaymentFeesJpaRepository qrPaymentFeesJpaRepository;
    private final MpmPrePaymentJpaRepository mpmPrePaymentJpaRepository;
    private final MpmApprovalPaymentJpaRepository mpmApprovalPaymentJpaRepository;

    /**
     * 현재 날짜를 기준으로 유효한 수수료를 조회
     * @param currency 결제 업체 통화
     * @return List<QrPaymentFees>
     */
    @Override
    public List<QrPaymentFees> loadActiveFees(Currency currency) {
        return qrPaymentFeesJpaRepository.findActiveFees(currency, Currency.KRW, LocalDate.now());
    }

    /**
     * 예비거래 정보 조회
     * @param id 예비거래 ID
     * @return MpmPrePayment
     */
    @Override
    public MpmPrePayment findMpmPrePaymentById(MpmPrePaymentId id) {
        return mpmPrePaymentJpaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("요청된 정보를 확인해 주세요."));
    }

    /**
     * MPM 예비거래 정보 저장
     * @param mpmPrePayment MPM 예비거래 정보
     */
    @Override
    public void save(MpmPrePayment mpmPrePayment) {
        // ID 생성
        boolean exists = mpmPrePaymentJpaRepository.existsById(
            new MpmPrePaymentId(
                mpmPrePayment.getPaymentId(),
                mpmPrePayment.getMemberId(),
                mpmPrePayment.getOrderId(),
                mpmPrePayment.getMerchantId(),
                mpmPrePayment.getCurrency()
            )
        );
        // 중복 거래 확인
        if (exists) {
            throw new EntityExistsException("동일한 MPM 예비거래 정보가 존재 합니다.");
        }
        mpmPrePaymentJpaRepository.save(mpmPrePayment);
    }

    /**
     * MPM 거래승인 요청 생성
     * @param mpmApprovalPayment MPM 거래승인 요청 정보
     */
    @Override
    public void save(MpmApprovalPayment mpmApprovalPayment) {
        if(mpmApprovalPaymentJpaRepository.existsById(mpmApprovalPayment.getApprovalId())) {
            throw new EntityExistsException("동일한 MPM 거래승인 정보가 존재 합니다.");
        }
        mpmApprovalPaymentJpaRepository.save(mpmApprovalPayment);
    }
}
