package qr.payment.config.datasource;


import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(WriteDataSourceProperties.class)
public class DataSourceConfig {

    private final WriteDataSourceProperties writeProps;

    @Bean
    public DataSource writeDataSource() {
        return DataSourceBuilder.create()
                .url(writeProps.getUrl())
                .username(writeProps.getUsername())
                .password(writeProps.getPassword())
                .driverClassName(writeProps.getDriverClassName())
                .build();
    }

}
