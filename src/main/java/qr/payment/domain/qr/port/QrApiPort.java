package qr.payment.domain.qr.port;

import qr.payment.domain.qr.entity.MpmQrOrder;

import java.util.Optional;

/**
 * 외부 QR 정보 연동을 위한 Port Interface
 */
public interface QrApiPort {

    Optional<MpmQrOrder> findMpmQrOrder(String memberId, String qrCode);

}
