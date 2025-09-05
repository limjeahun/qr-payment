package qr.payment.infrastructure.events.subscriber;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import qr.payment.application.events.dto.EventWrapper;
import qr.payment.application.events.port.in.EventHandler;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageSubscriber {
    private final List<EventHandler> eventHandlers; // 모든 EventHandler 구현체를 주입받음

    public void handleMessage(EventWrapper eventWrapper) {
        try {
            String eventType = eventWrapper.getEventType();
            String payload = eventWrapper.getPayload();

            for (EventHandler handler : eventHandlers) {
                if (handler.canHandle(eventType)) {
                    handler.handle(payload);
                    return;
                }
            }
        } catch (Exception e) {
            log.error("Redis Message 에러", e);
        }
    }
}
