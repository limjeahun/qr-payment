package qr.payment.presentation.payment.response;

import io.swagger.v3.oas.annotations.media.Schema;
import qr.payment.application.payment.dto.MpmApprovalResult;
import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;

public record MpmApprovalResponse(
        @Schema(description = "회원식별번호", type = "String")
        String memberId,

        @Schema(description = "결제 금액(원)", type = "BigDecimal")
        BigDecimal krwAmount,

        @Schema(description = "결제 금액(해외)", type = "BigDecimal")
        BigDecimal amount,

        @Schema(description = "통화 코드", type = "Currency")
        Currency currency,

        @Schema(description = "업체 수수료", type = "BigDecimal")
        BigDecimal externalFee,

        @Schema(description = "내부 수수료", type = "BigDecimal")
        BigDecimal internalFee
) {

    public static MpmApprovalResponse from(MpmApprovalResult result){
        return new MpmApprovalResponse(
                result.memberId(),
                result.krwAmount(),
                result.amount(),
                result.currency(),
                result.externalFee(),
                result.internalFee()
        );
    }

}
