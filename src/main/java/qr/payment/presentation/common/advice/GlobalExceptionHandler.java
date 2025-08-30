package qr.payment.presentation.common.advice;

import jakarta.persistence.EntityExistsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import qr.payment.presentation.common.exception.BusinessException;
import qr.payment.presentation.common.response.ErrorResponse;

import java.util.concurrent.CompletionException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBindException(BindException e) {
        log.info("BindException: {}", e.getMessage(), e);
        ErrorResponse response = ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "유효성 검사 실패",
                "한 개 이상의 필드의 값이 유효하지 않습니다."
        );

        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            response = response.addValidation(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return response;
    }

    /**
     * annotation @RequestParam으로 선언한 타입과 다른 타입으로 요청한 경우 발생되는 예외를 핸들링
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.info("MethodArgumentTypeMismatchException: {}", e.getMessage(), e);

        String parameterName = e.getParameter().getParameterName();
        Object value = e.getValue();
        String expectedType = e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown";

        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s.", value,
                parameterName, expectedType);

        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "Invalid Request Parameter",
                message);
    }


    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleBusinessException(BusinessException e) {
        log.warn("BusinessException [{}]: {}", e.getClass().getSimpleName(), e.getMessage(), e);
        return ErrorResponse.of(
                HttpStatus.CONFLICT,
                e.getMessage(),
                e.getDetail());
    }

    @ExceptionHandler(EntityExistsException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleEntityExistsException(EntityExistsException e) {
        log.info("EntityExistsException: {}", e.getMessage(), e);
        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "이미 동일한 데이터가 존재합니다.",
                e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException e) {
        log.info("IllegalArgumentException: {}", e.getMessage(), e);
        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "입력값이 유효하지 않습니다.",
                e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleRuntimeException(RuntimeException e) {
        log.error("RuntimeException: {}", e.getMessage(), e);
        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "예상치 못한 예외 발생",
                "예상치 못한 예외 발생. 핸들링 작업이 필요합니다.");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleException(Exception e) {
        log.error("Exception: {}", e.getMessage(), e);
        return ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "서버 오류",
                "서버 내부 오류입니다. 관리자에게 문의하세요.");
    }

    /**
     * CompletableFuture 내에서 발생한 예외를 처리.
     * 원인(cause)을 추출하여 실제 비즈니스 예외에 맞게 동적으로 HTTP 상태 코드와 응답을 생성한다.
     */
    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<ErrorResponse> handleCompletionException(CompletionException e) {
        Throwable cause = e.getCause();
        log.warn("CompletionException occurred, unwrapping cause: {}", cause != null ? cause.getClass().getSimpleName() : "null", e);
        // BusinessException 처리
        if (cause instanceof BusinessException be) {
            ErrorResponse errorResponse = handleBusinessException(be);
            return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
        // IllegalArgumentException 처리
        if (cause instanceof IllegalArgumentException iae) {
            ErrorResponse errorResponse = handleIllegalArgumentException(iae);
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
        // EntityExistsException 처리
        if (cause instanceof EntityExistsException eee) {
            ErrorResponse errorResponse = handleEntityExistsException(eee);
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        // 처리할 수 없는 모든 그 외의 예외는 500 서버 오류로 응답
        ErrorResponse errorResponse = ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "서버 오류",
                "비동기 처리 중 알 수 없는 오류가 발생했습니다.");
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
