package qr.payment.domain.qr.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum PaymentType {
    MPM("0117"),
    CPM("0116");

    private final String code;

    public static PaymentType fromName(String name) {
        return Arrays.stream(PaymentType.values())
                .filter(type -> type.name().equals(name))
                .findFirst()
                .orElse(null);
    }

}
