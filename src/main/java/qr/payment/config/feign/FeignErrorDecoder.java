package qr.payment.config.feign;

import feign.Response;
import feign.codec.ErrorDecoder;

public class FeignErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 404 -> new RuntimeException("결제 정보를 찾을 수 없습니다.");
            case 500 -> new RuntimeException("서버 내부 오류가 발생했습니다.");
            default -> new RuntimeException("API 호출 중 오류가 발생했습니다.");
        };
    }
}
