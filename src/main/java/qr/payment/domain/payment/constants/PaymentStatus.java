package qr.payment.domain.payment.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum PaymentStatus {
    REQUESTED("결제 요청됨"),
    FAILED("실패");

    private final String detail;

    public static PaymentStatus fromName(String name){
        return Arrays.stream(PaymentStatus.values())
                .filter(type -> type.name().equals(name.toUpperCase()))
                .findFirst()
                .orElse(FAILED);
    }
}
