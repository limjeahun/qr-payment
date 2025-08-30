package qr.payment.presentation.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import qr.payment.application.payment.PaymentCommandService;
import qr.payment.application.payment.PaymentQueryService;
import qr.payment.application.payment.dto.MpmApprovalResult;
import qr.payment.application.payment.dto.MpmPrePaymentResult;
import qr.payment.application.payment.dto.PaymentInfoResult;
import qr.payment.presentation.common.response.BaseResponse;
import qr.payment.presentation.payment.request.MpmApprovalPaymentRequest;
import qr.payment.presentation.payment.request.MpmPrePaymentRequest;
import qr.payment.presentation.payment.response.MpmApprovalResponse;
import qr.payment.presentation.payment.response.MpmPrePaymentResponse;
import qr.payment.presentation.payment.response.PaymentInfoResponse;
import qr.payment.presentation.payment.spec.PaymentSpec;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@RequiredArgsConstructor
public class PaymentController implements PaymentSpec {

    private final PaymentCommandService commandService;
    private final PaymentQueryService queryService;

    @PostMapping("/mpm/pre-payment")
    public BaseResponse<MpmPrePaymentResponse> mpmPrePayment(@RequestBody @Valid MpmPrePaymentRequest request) {
        MpmPrePaymentResult result = commandService.mpmPrePayment(request.toCommand());
        return BaseResponse.created(MpmPrePaymentResponse.from(result));
    }

    @PostMapping("/mpm/approval-payment")
    public BaseResponse<MpmApprovalResponse> mpmApprovalPayment(@RequestBody @Valid MpmApprovalPaymentRequest request) {
        MpmApprovalResult result = commandService.mpmApprovalPayment(request.toCommand());
        return BaseResponse.created(MpmApprovalResponse.from(result));
    }

    @GetMapping("/{memberId}")
    public BaseResponse<List<PaymentInfoResponse>> findPaymentsByMemberId(@PathVariable String memberId) {
        List<PaymentInfoResult> results = queryService.findPaymentsByMemberId(memberId);
        return BaseResponse.ok(PaymentInfoResponse.from(results));
    }

    @GetMapping("/detail/{approvalId}")
    public BaseResponse<PaymentInfoResponse> findPaymentById(@PathVariable String approvalId) {
        PaymentInfoResult result = queryService.findPaymentById(approvalId);
        return BaseResponse.ok(PaymentInfoResponse.from(result));
    }

}
