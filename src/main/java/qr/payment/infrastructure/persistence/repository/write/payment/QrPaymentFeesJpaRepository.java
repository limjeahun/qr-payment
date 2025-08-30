package qr.payment.infrastructure.persistence.repository.write.payment;

import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.QrPaymentFees;

import java.time.LocalDate;
import java.util.List;

public interface QrPaymentFeesJpaRepository extends JpaRepository<QrPaymentFees, Long> {
    /**
     * 특정 날짜 기준으로 유효한 수수료 정책을 조회
     * @param externalCurrency 결제 외화 통화
     * @param internalCurrency 원 통화
     * @param currentDate 기준 날짜
     * @return List<QrPaymentFees>
     */
    @Query("SELECT fee FROM QrPaymentFees fee " +
            "WHERE fee.applyFrom <= :currentDate " +
            "AND (fee.applyTo IS NULL OR fee.applyTo >= :currentDate) " +
            "AND fee.currency IN (:externalCurrency, :internalCurrency) "
    )
    List<QrPaymentFees> findActiveFees(
            @Param("externalCurrency") Currency externalCurrency,
            @Param("internalCurrency") Currency internalCurrency,
            @Param("currentDate")      LocalDate currentDate
    );

}
