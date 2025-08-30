package qr.payment.domain.payment.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Currency {
    KRW("대한민국 원"),
    USD("미국 달러"),
    CNY("중국 위안"),
    JPY("일본 엔");

    private final String description;

    public static Currency fromName(String name){
        return Arrays.stream(Currency.values())
                .filter(type -> type.name().equals(name.toUpperCase()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("""
                        '%s' 해당 응답 코드는 존재하지 않습니다.
                        """.formatted(name))
                );
    }

}
