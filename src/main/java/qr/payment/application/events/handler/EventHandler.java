package qr.payment.application.events.handler;

public interface EventHandler {
    boolean canHandle(String eventType); // 이 핸들러가 처리할 수 있는 이벤트 타입인지 확인
    void handle(String payload);         // 실제 처리 로직
}
