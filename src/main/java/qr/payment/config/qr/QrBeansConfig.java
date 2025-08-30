package qr.payment.config.qr;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import qr.payment.domain.qr.port.QrApiPort;
import qr.payment.domain.qr.repository.QrRepository;
import qr.payment.domain.qr.service.QrDomainService;


@Configuration
public class QrBeansConfig {

    @Bean
    public QrDomainService qrDomainService(QrRepository qrRepository, QrApiPort qrApiPort) {
        return new QrDomainService(qrRepository, qrApiPort);
    }


}
