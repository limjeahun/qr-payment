package qr.payment.presentation.common.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public record BaseResponse<T>(
	int code,
	String message,
	T data
) {

	// 200 OK 응답
	public static <T> BaseResponse<T> ok(T data) {
		return new BaseResponse<>(HttpStatus.OK.value(), "요청이 정상적으로 처리되었습니다.", data);
	}

	// 201 Created 응답
	public static <T> BaseResponse<T> created(T data) {
		return new BaseResponse<>(HttpStatus.CREATED.value(), "리소스가 성공적으로 생성되었습니다.", data);
	}

	public static <T> ResponseEntity<BaseResponse<T>> toResponseEntity(BaseResponse<T> response) {
		return new ResponseEntity<>(response, HttpStatus.valueOf(response.code()));
	}
}
