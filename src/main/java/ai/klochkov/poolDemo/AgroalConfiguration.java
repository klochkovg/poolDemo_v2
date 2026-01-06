package ai.klochkov.poolDemo;

import io.agroal.api.AgroalDataSource;
import io.agroal.api.configuration.AgroalDataSourceConfiguration;
import io.agroal.api.configuration.supplier.AgroalDataSourceConfigurationSupplier;
import io.agroal.api.security.NamePrincipal;
import io.agroal.api.security.SimplePassword;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.Duration;

@Configuration
public class AgroalConfiguration {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.agroal.maximum-pool-size}")
    private int maxPoolSize;

    @Value("${spring.agroal.connection-timeout}")
    private int connectionTimeout;

    @Value("${spring.agroal.idle-timeout}")
    private int idleTimeout;

    @Value("${spring.agroal.max-lifetime}")
    private int maxLifetime;

    @Value("${spring.agroal.reap-timeout}")
    private int reapTimeout;

    @Value("${spring.agroal.leak-timeout}")
    private int leakTimeout;



    @Bean("agroalDataSource")
    public DataSource dataSource(MeterRegistry meterRegistry) throws SQLException {
        AgroalDataSourceConfigurationSupplier configuration = new AgroalDataSourceConfigurationSupplier()
                .dataSourceImplementation(AgroalDataSourceConfiguration.DataSourceImplementation.AGROAL)
                .connectionPoolConfiguration( cp -> cp
                                .maxSize(maxPoolSize)
                                .acquisitionTimeout(Duration.ofMillis(connectionTimeout))
                                .idleValidationTimeout(Duration.ofMillis(idleTimeout))
                                .maxLifetime(Duration.ofMillis(maxLifetime))
                                .reapTimeout(Duration.ofMillis(reapTimeout))
                                .leakTimeout(Duration.ofMillis(leakTimeout))
                                .connectionFactoryConfiguration(cf -> cf
                                        .jdbcUrl(url)
                                        .principal(new NamePrincipal(username))
                                        .credential( new SimplePassword(password))
                                )
                        ).metricsEnabled();
        return agroalDataSource(meterRegistry, configuration);
    }

    private DataSource agroalDataSource(MeterRegistry registry, AgroalDataSourceConfigurationSupplier configuration) throws SQLException {
        AgroalDataSource dataSource = AgroalDataSource.from(configuration);
        registry.gauge("agroal.leakDetectionCount", dataSource, ds -> ds.getMetrics().leakDetectionCount());
        registry.gauge("agroal.activeCount", dataSource, ds -> ds.getMetrics().activeCount());
        return dataSource;
    }
}
