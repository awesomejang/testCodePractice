package com.liar.mca;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("rds.did.datasource")
@Getter
@Setter
public class RdsMcaDataSourceProperties {
    private String jdbcUrl;
    private String userName;
    private String password;
    private String driverClassName;
    private int maximumPoolSize;
    private int minimumIdle;
    private int idleTimeout;
    private int maxLifetime;
    private int connectionTimeout;
    private int leakDetectionThreshold;
}
