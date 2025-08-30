package qr.payment.presentation.qr.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import qr.payment.application.qr.QrCommandService;
import qr.payment.application.qr.dto.QrScanResult;
import qr.payment.presentation.common.response.BaseResponse;
import qr.payment.presentation.qr.request.QrScanRequest;
import qr.payment.presentation.qr.response.QrScanResponse;
import qr.payment.presentation.qr.spec.QrSpec;

/**
 * QR 결제 관리
 */
@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@RequiredArgsConstructor
public class QrController implements QrSpec {
    /**QR 변경 서비스*/
    private final QrCommandService qrCommandService;

    @PostMapping("/qr/verification")
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<QrScanResponse> qrVerification(@Valid @RequestBody QrScanRequest request) {
        QrScanResult result = qrCommandService.scan(request.toCommand());
        return BaseResponse.created(QrScanResponse.from(result));
    }

}
