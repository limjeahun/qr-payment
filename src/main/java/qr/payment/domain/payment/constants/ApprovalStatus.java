package qr.payment.domain.payment.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ApprovalStatus {

    SUCCEEDED("승인 완료"),
    FAILED("승인 실패(거절)"),
    CANCELED("승인 취소");

    private final String detail;

    public static ApprovalStatus fromName(String name){
        return Arrays.stream(ApprovalStatus.values())
                .filter(type -> type.name().equals(name.toUpperCase()))
                .findFirst()
                .orElse(CANCELED);
    }

}
