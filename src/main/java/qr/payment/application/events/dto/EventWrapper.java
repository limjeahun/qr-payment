package qr.payment.application.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EventWrapper {
    private String eventType; // 이벤트 타입을 식별하는 문자열
    private String payload;   // 실제 데이터 (JSON 문자열 형태)
}
