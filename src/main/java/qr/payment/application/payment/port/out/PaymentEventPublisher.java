package qr.payment.application.payment.port.out;

import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.qr.entity.MpmQrOrder;

public interface PaymentEventPublisher {
    void publish(MpmApprovalPayment payment, MpmPrePayment prePayment, MpmQrOrder mpmQrOrder);
}
