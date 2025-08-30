package qr.payment.infrastructure.external.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmApprovalPayment;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionNotificationResponse(
        @JsonProperty("result_code")
        String resultCode,

        @JsonProperty("result_msg")
        String resultMsg,

        @JsonProperty("order_info")
        OrderInfo orderInfo
) {
    private record OrderInfo(
            @JsonProperty("approval_id")
            String approvalId,

            @JsonProperty("payment_id")
            String paymentId,

            @JsonProperty("member_id")
            String memberId,

            @JsonProperty("currency")
            String currency,

            @JsonProperty("amount")
            BigDecimal amount,

            @JsonProperty("approval_status")
            String approvalStatus
    ) {

    }

        public TransactionNotificationResponse{
                Objects.requireNonNull(orderInfo, "orderInfo IS NULL");
        }

        /**
         * 승인거래 정보 생성
         * @return MpmApprovalPayment
         */
    public MpmApprovalPayment toDomain() {
            return new MpmApprovalPayment(
                this.orderInfo.approvalId,
                this.orderInfo.paymentId,
                this.orderInfo.memberId,
                Currency.fromName(this.orderInfo.currency),
                this.orderInfo.amount,
                ApprovalStatus.fromName(this.orderInfo.approvalStatus)
            );
    }

}
