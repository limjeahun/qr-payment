package qr.payment.presentation.payment.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import qr.payment.application.payment.command.MpmPrePaymentCommand;
import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;

/**
 * MPM 예비거래 요청
 */
public record MpmPrePaymentRequest(
        @Schema(description = "회원식별번호", type = "String", example = "W000252746")
        @NotEmpty(message = "회원식별번호가 존재하지 않습니다.")
        @Size(min = 10, max = 20, message = "회원식별번호는 10자리여야 합니다. ")
        String memberId,

        @Schema(description = "통화 코드", type = "String", example = "CNY")
        @NotEmpty(message = "통화 코드가 존재하지 않습니다.")
        @Size(min = 3, max = 3, message = "통화 코드는 3자리여야 합니다.")
        String currency,

        @Schema(description = "주문 번호", type = "Long", example = "8095292871")
        @NotNull(message = "주문번호가 존재하지 않습니다.")
        @Digits(integer = 10, fraction = 0, message = "주문번호는 10자리 정수여야 합니다.")
        Long orderId,

        @Schema(description = "결제 금액", type = "BigDecimal", example = "11650")
        @NotNull(message = "금액은 필수 입력값입니다.")
        @DecimalMin(value = "0.01", message = "금액은 0보다 커야 합니다.")
        BigDecimal amount,

        @Schema(description = "가맹점 ID", type = "String", example = "3043147837466760936955")
        @NotEmpty(message = "가맹점 ID가 존재하지 않습니다.")
        @Size(max = 30, message = "가맹점 ID는 최대 30자까지 가능합니다.")
        String merchantId
) {

        public MpmPrePaymentCommand toCommand() {
                return new MpmPrePaymentCommand(
                        memberId,
                        Currency.fromName(currency),
                        orderId,
                        amount,
                        merchantId
                );
        }

}
