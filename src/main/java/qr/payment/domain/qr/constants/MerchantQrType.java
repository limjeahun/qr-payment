package qr.payment.domain.qr.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum MerchantQrType {
    STATIC("00"),
    DYNAMIC("01");

    private final String code;

    public static MerchantQrType fromAmount(BigDecimal amount) {
        return amount.compareTo(BigDecimal.ZERO) > 0 ? MerchantQrType.DYNAMIC : MerchantQrType.STATIC;
    }

    public static MerchantQrType fromCode(String code) {
        return Arrays.stream(MerchantQrType.values())
                .filter(type -> type.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("""
                        '%s' 해당 응답 코드는 존재하지 않습니다.
                        """.formatted(code))
                );
    }


}
