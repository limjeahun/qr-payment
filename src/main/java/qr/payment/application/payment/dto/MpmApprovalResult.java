package qr.payment.application.payment.dto;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmApprovalPayment;

import java.math.BigDecimal;

public record MpmApprovalResult(
        String memberId,
        BigDecimal krwAmount,
        BigDecimal amount,
        Currency currency,
        BigDecimal externalFee,
        BigDecimal internalFee
) {
    public static MpmApprovalResult from(MpmApprovalPayment mpmApprovalPayment) {
        return new MpmApprovalResult(
                mpmApprovalPayment.getMemberId(),
                mpmApprovalPayment.getFinalKrwAmount(),
                mpmApprovalPayment.getAmount(),
                mpmApprovalPayment.getCurrency(),
                mpmApprovalPayment.getExternalFee(),
                mpmApprovalPayment.getInternalFee()
        );
    }
}
