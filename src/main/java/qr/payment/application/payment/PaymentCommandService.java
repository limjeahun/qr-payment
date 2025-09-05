package qr.payment.application.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qr.payment.application.payment.command.MpmApprovalPaymentCommand;
import qr.payment.application.payment.command.MpmPrePaymentCommand;
import qr.payment.application.payment.dto.MpmApprovalResult;
import qr.payment.application.payment.dto.MpmPrePaymentResult;
import qr.payment.application.payment.port.out.PaymentEventPublisher;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.payment.entity.MpmPrePaymentId;
import qr.payment.domain.payment.entity.QrPaymentFees;
import qr.payment.application.payment.port.out.PaymentApiPort;
import qr.payment.application.payment.port.out.PaymentRepository;
import qr.payment.domain.payment.value.AssetInfo;
import qr.payment.domain.payment.value.ExchangeRateInfo;
import qr.payment.domain.payment.value.PaymentCalculation;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.application.qr.port.out.QrRepository;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCommandService {

    private final PaymentRepository paymentRepository;
    private final PaymentApiPort paymentApiPort;
    private final QrRepository qrRepository;
    private final PaymentEventPublisher eventPublisher;


    /**
     * 1. MPM 주문 요청 정보 확인
     * 2. 자산 정보 및 잔액 확인
     * 3. 가맹점 주문요청 및 예비거래 생성
     * @param command 예비거래 생성 Command
     * @return MpmPrePaymentResult
     */
    @Transactional
    public MpmPrePaymentResult mpmPrePayment(MpmPrePaymentCommand command) {
        // 1. 주문 정보 조회 및 유효성 검증
        MpmQrOrder mpmQrOrder = findAndValidateMpmQrOrder(command);
        // 2. 결제 계산 객체 생성 및 잔액 검증
        PaymentCalculation paymentCalculation = createAndValidatePaymentCalculation(command);
        // 3. 예비 거래 생성 및 저장
        MpmPrePayment mpmPrePayment = createPrePayment(mpmQrOrder, paymentCalculation);
        return MpmPrePaymentResult.from(mpmPrePayment);
    }

    /**
     * 거래승인 요청
     * @param command 거래승인요청 Command
     * @return MpmApprovalResult
     */
    @Transactional
    public MpmApprovalResult mpmApprovalPayment(MpmApprovalPaymentCommand command) {
        // 1. 예비 거래 정보 조회 및 유효성 검증
        MpmPrePayment prePayment = findAndValidateMpmPrePayment(command);
        MpmQrOrder mpmQrOrder = qrRepository.findById(prePayment.getOrderId(), prePayment.getMemberId(), prePayment.getMerchantId());
        // 2. 결제 계산 객체 생성 및 잔액 검증
        AssetInfo assetInfo = paymentApiPort.findAssetInfo(command.memberId(), command.currency());
        PaymentCalculation paymentCalculation = createAndValidatePaymentCalculation(
                prePayment.getAmount(), assetInfo, command.currency()
        );
        // 3. 결제 처리 (포인트 자동 충전 및 차감)
        processPayment(command.memberId(), assetInfo, paymentCalculation);
        // 4. 거래 결과 처리 및 저장
        MpmApprovalPayment approvalPayment = processTransactionResult(prePayment, paymentCalculation);
        // 5. 통합 결제정보 Redis Document 생성
        eventPublisher.publish(approvalPayment, prePayment, mpmQrOrder);
        return MpmApprovalResult.from(approvalPayment);
    }

    /**
     * MPM 가맹점주문내역 정보 조회 및 결제 가능 유무 체크
     * @param command 예비거래 생성 Command
     * @return MpmQrOrder
     */
    private MpmQrOrder findAndValidateMpmQrOrder(MpmPrePaymentCommand command) {
        MpmQrOrder mpmQrOrder = qrRepository.findById(command.orderId(), command.memberId(), command.merchantId());
        if (!mpmQrOrder.isPayable()) {
            throw new IllegalArgumentException("결제가 불가능한 주문 입니다.");
        }
        return mpmQrOrder;
    }

    /**
     * 예비거래 정보 조회 및 결제 가능한지 검증
     * @param command 거래승인요청 Command
     * @return MpmPrePayment
     */
    private MpmPrePayment findAndValidateMpmPrePayment(MpmApprovalPaymentCommand command) {
        MpmPrePayment prePayment = paymentRepository.findMpmPrePaymentById(
                new MpmPrePaymentId(
                        command.paymentId(),
                        command.memberId(),
                        command.orderId(),
                        command.merchantId(),
                        command.currency()
                )
        );
        if (!prePayment.isPayable()) {
            throw new IllegalArgumentException("결제가 불가능한 주문 입니다.");
        }
        return prePayment;
    }

    /**
     * 결제 계산에 필요한 정보를 조회하고, 계산 객체를 생성한 뒤 잔액을 검증
     * @param command 예비거래 생성 Command
     * @return PaymentCalculation
     */
    private PaymentCalculation createAndValidatePaymentCalculation(MpmPrePaymentCommand command) {
        AssetInfo assetInfo = paymentApiPort.findAssetInfo(command.memberId(), command.currency());
        return createAndValidatePaymentCalculation(command.amount(), assetInfo, command.currency());
    }

    /**
     * 결제 계산에 필요한 정보를 조회하고, 계산 객체를 생성한 뒤 잔액을 검증
     * @param amount 결제 금액
     * @param assetInfo 자산정보
     * @param currency 통화
     * @return PaymentCalculation
     */
    private PaymentCalculation createAndValidatePaymentCalculation(BigDecimal amount, AssetInfo assetInfo, Currency currency) {
        ExchangeRateInfo exchangeRateInfo = paymentApiPort.loadExchangeRate(currency, Currency.KRW);
        List<QrPaymentFees> qrPaymentFees = paymentRepository.loadActiveFees(currency);

        PaymentCalculation paymentCalculation = PaymentCalculation.of(amount, assetInfo, exchangeRateInfo, qrPaymentFees);

        if (!paymentCalculation.isPayable()) {
            throw new IllegalArgumentException("잔액이 부족 합니다.");
        }
        return paymentCalculation;
    }

    /**
     * 예비 거래를 생성하고 저장
     * @param mpmQrOrder MPM 가맹점주문내역 정보
     * @param paymentCalculation 결제 금액 + 환율 + 수수료 적용
     * @return MpmPrePayment
     */
    private MpmPrePayment createPrePayment(MpmQrOrder mpmQrOrder, PaymentCalculation paymentCalculation) {
        MpmPrePayment mpmPrePayment = paymentApiPort.requestMerchantOrder(mpmQrOrder);
        mpmPrePayment.updateFromPaymentCalculation(paymentCalculation);
        paymentRepository.save(mpmPrePayment);
        return mpmPrePayment;
    }

    /**
     * 포인트 자동 충전 및 결제
     * @param memberId 회원 ID
     * @param assetInfo 자산 정보
     * @param paymentCalculation 결제 금액 + 환율 + 수수료 적용
     */
    private void processPayment(String memberId, AssetInfo assetInfo, PaymentCalculation paymentCalculation) {
        BigDecimal totalKrwAmount = paymentCalculation.getTotalKrwAmount();
        BigDecimal chargePoint = assetInfo.needsAutoChargePoint(totalKrwAmount);

        if (chargePoint.compareTo(BigDecimal.ZERO) > 0) {
            paymentApiPort.chargePoint(memberId, assetInfo.accountNo(), chargePoint);
        }
        paymentApiPort.deductPoint(memberId, totalKrwAmount);
    }

    /**
     * 거래 결과를 통보하고 후처리한 뒤 저장
     * @param prePayment MPM 예비거래
     * @param paymentCalculation 결제 금액 + 환율 + 수수료 적용
     * @return MpmApprovalPayment
     */
    private MpmApprovalPayment processTransactionResult(MpmPrePayment prePayment, PaymentCalculation paymentCalculation) {
        MpmApprovalPayment approvalPayment = paymentApiPort.notifyTransactionResult(prePayment);
        approvalPayment.updateFromPaymentCalculation(paymentCalculation);
        paymentRepository.save(approvalPayment);
        return approvalPayment;
    }

}
