package qr.payment.domain.qr.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    PENDING("0011"),
    EXPIRED("0012"),
    CANCELED("0013");

    private final String code;

    public static OrderStatus fromCode(String code) {
        if (code.isEmpty()) {
            return EXPIRED; // 기본값
        }

        return Arrays.stream(OrderStatus.values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElse(EXPIRED);
    }

}
