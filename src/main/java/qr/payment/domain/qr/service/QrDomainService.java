package qr.payment.domain.qr.service;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;
import qr.payment.application.qr.port.out.QrApiPort;
import qr.payment.application.qr.port.out.QrRepository;
import qr.payment.domain.qr.value.QrScanSpec;
import qr.payment.presentation.common.exception.BusinessException;


@RequiredArgsConstructor
public class QrDomainService {

    private final QrRepository qrRepository;
    private final QrApiPort qrApiPort;

    /**
     * 스캔된 qr 정보 저장
     * @param spec  QR 스캔 정보
     * @return QrInformation
     */
    public QrInformation saveQrScanInfo(QrScanSpec spec) {
        if(qrRepository.existsByTransactionId(spec.transactionId())){
            throw new BusinessException("이미 스캔한 QR 코드가 존재합니다.");
        }
        QrInformation qr = QrInformation.createFromScanQrSpec(spec);
        qrRepository.save(qr);
        return qr;
    }

    /**
     * Port 를 통해 외부 가맹점 주문조회 및 검증 된 정보 저장
     * @param spec QR 스캔 정보
     * @return MpmQrOrder
     */
    public MpmQrOrder verifyAndSaveMpmQrOrder(QrScanSpec spec) {
        MpmQrOrder mpmQrOrder = qrApiPort.findMpmQrOrder(spec.memberId(), spec.qrCode())
                .orElseThrow(() -> new BusinessException("잘못된 QR 코드 입니다."));
        qrRepository.save(mpmQrOrder);
        return mpmQrOrder;
    }
}
