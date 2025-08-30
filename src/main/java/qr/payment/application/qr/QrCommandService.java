package qr.payment.application.qr;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import qr.payment.application.qr.command.ScanQrCommand;
import qr.payment.application.qr.dto.QrScanResult;
import qr.payment.common.pipeline.TypedThreadAsyncPipeline;
import qr.payment.common.pipeline.TypedThreadAsyncPipeline.TaskKey;
import qr.payment.config.thread.AsyncPipelineConfig.AsyncPipelineFactory;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;
import qr.payment.domain.qr.service.QrDomainService;
import qr.payment.domain.qr.value.QrScanSpec;
import qr.payment.presentation.common.exception.BusinessException;

/**
 * qr 처리 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QrCommandService {
    private final QrDomainService qrDomainService;
    private final AsyncPipelineFactory asyncPipelineFactory;
    private final TransactionTemplate saveQrInfoTxTemplate;
    private final TransactionTemplate verifyAndSaveOrderTxTemplate;

    private static final TaskKey<QrInformation> QR_INFO_TASK = new TaskKey<>("qr");
    private static final TaskKey<MpmQrOrder> MPM_ORDER_TASK = new TaskKey<>("order");

    /**
     * qr 코드 검증 후 저장
     * @param command 스캔한 qr 코드를 검증 후 전달
     * @return qr 코드 검증 후 저장된 정보 결과
     */
    public QrScanResult scan(ScanQrCommand command) {
        TypedThreadAsyncPipeline.PipelineResult result = asyncPipelineFactory.create(QrScanSpec.class)
                .withParameter(QrScanSpec.from(command))
                // addTask 호출 시 정의해둔 TaskKey 를 사용
                .addTaskTransactional(QR_INFO_TASK, qrDomainService::saveQrScanInfo, saveQrInfoTxTemplate)
                .addTaskTransactional(MPM_ORDER_TASK, qrDomainService::verifyAndSaveMpmQrOrder, verifyAndSaveOrderTxTemplate)
                // 예외 처리 추가 (옵션)
                .addException(MPM_ORDER_TASK, throwable -> {
                    log.error("QR 정보 저장 실패", throwable);
                    Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                    throw new BusinessException(cause.getMessage());
                })
                .executeAndGetResults();
        // PipelineResult에서 TaskKey를 이용해 타입 캐스팅 없이 결과를 바로 가져옴
        return QrScanResult.from(result.get(QR_INFO_TASK), result.get(MPM_ORDER_TASK));
    }


}
