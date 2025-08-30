package qr.payment.presentation.qr.spec;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import qr.payment.presentation.common.response.BaseResponse;
import qr.payment.presentation.qr.request.QrScanRequest;
import qr.payment.presentation.qr.response.QrScanResponse;


@Tag(name = "QR 관리", description = "QR 관리 API")
public interface QrSpec {

    @Operation(summary = "MPM QR 검증 요청", description = "MPM QR 검증 요청 API")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201", description = "QR 검증에 성공하였습니다.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = QrScanResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "필드의 값이 유효하지 않습니다.", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "시스템 오류 입니다. 관리자에 문의 하세요.", content = @Content(mediaType = "application/json"))
    })
    BaseResponse<QrScanResponse> qrVerification(QrScanRequest request);

}
