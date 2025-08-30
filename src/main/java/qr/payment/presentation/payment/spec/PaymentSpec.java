package qr.payment.presentation.payment.spec;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import qr.payment.presentation.common.response.BaseResponse;
import qr.payment.presentation.payment.request.MpmApprovalPaymentRequest;
import qr.payment.presentation.payment.request.MpmPrePaymentRequest;
import qr.payment.presentation.payment.response.MpmApprovalResponse;
import qr.payment.presentation.payment.response.MpmPrePaymentResponse;
import qr.payment.presentation.payment.response.PaymentInfoResponse;

import java.util.List;

@Tag(name = "QR 결제 관리", description = "QR 결제 관리 API")
public interface PaymentSpec {

    @Operation(summary = "예비거래 요청", description = "예비거래 요청 API")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201", description = "결제에 성공하였습니다.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MpmPrePaymentResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "300", description = "잘못된 거래정보 입니다.", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "결제에 실패 했습니다.", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "시스템 오류 입니다. 관리자에 문의 하세요.", content = @Content(mediaType = "application/json"))
    })
    BaseResponse<MpmPrePaymentResponse> mpmPrePayment(@RequestBody @Valid MpmPrePaymentRequest request);

    @Operation(summary = "결제승인 요청", description = "결제승인 요청 API")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201", description = "결제가 승인되었습니다.",
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = MpmApprovalResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "300", description = "잘못된 거래정보 입니다.", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "결제에 실패 했습니다.", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "시스템 오류 입니다. 관리자에 문의 하세요.", content = @Content(mediaType = "application/json"))
    })
    BaseResponse<MpmApprovalResponse> mpmApprovalPayment(@RequestBody @Valid MpmApprovalPaymentRequest request);

    @Operation(summary = "회원 QR 결제목록 조회", description = "회원 QR 결제목록 조회 API")
    BaseResponse<List<PaymentInfoResponse>> findPaymentsByMemberId(@PathVariable String memberId);

    @Operation(summary = "회원 QR 결제 상세정보 조회", description = "회원 QR 결제 상세정보 조회 API")
    BaseResponse<PaymentInfoResponse> findPaymentById(@PathVariable String approvalId);

}
