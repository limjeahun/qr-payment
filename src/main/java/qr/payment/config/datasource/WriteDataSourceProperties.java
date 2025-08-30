package qr.payment.config.datasource;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "spring.datasource.write")
public class WriteDataSourceProperties {
    private String url;
    private String username;
    private String password;
    private String driverClassName;
}
