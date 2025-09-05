package qr.payment.config.qr;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import qr.payment.application.qr.port.out.QrApiPort;
import qr.payment.application.qr.port.out.QrRepository;
import qr.payment.domain.qr.service.QrDomainService;


@Configuration
public class QrBeansConfig {

    @Bean
    public QrDomainService qrDomainService(QrRepository qrRepository, QrApiPort qrApiPort) {
        return new QrDomainService(qrRepository, qrApiPort);
    }


}
