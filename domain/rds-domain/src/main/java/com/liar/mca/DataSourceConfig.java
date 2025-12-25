package com.liar.mca;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration("rdsDidDataSourceConfig")
@EnableTransactionManagement
@EnableJpaRepositories(
    entityManagerFactoryRef = "rdsMcaEntityManagerFactory",
    transactionManagerRef = "rdsMcaTransactionManager",
    basePackages = {"com.liar.mca.repository"}
)
@RequiredArgsConstructor
public class DataSourceConfig {
    private final RdsMcaDataSourceProperties rdsMcaDataSourceProperties;

    @Bean("rdsMcaDataSource")
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(rdsMcaDataSourceProperties.getJdbcUrl());
        dataSource.setUsername(rdsMcaDataSourceProperties.getUserName());
        dataSource.setPassword(rdsMcaDataSourceProperties.getPassword());
        dataSource.setDriverClassName(rdsMcaDataSourceProperties.getDriverClassName());
        dataSource.setMaximumPoolSize(rdsMcaDataSourceProperties.getMaximumPoolSize());
        dataSource.setMinimumIdle(rdsMcaDataSourceProperties.getMinimumIdle());
        dataSource.setConnectionTimeout(rdsMcaDataSourceProperties.getConnectionTimeout());
        dataSource.setLeakDetectionThreshold(rdsMcaDataSourceProperties.getLeakDetectionThreshold());
        dataSource.setMaxLifetime(rdsMcaDataSourceProperties.getMaxLifetime());
        dataSource.setIdleTimeout(rdsMcaDataSourceProperties.getIdleTimeout());

        return dataSource;
    }

    @Bean("rdsMcaEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("rdsMcaDataSource") DataSource dataSource
    ) {
        return builder
                .dataSource(dataSource)
                .packages("com.liar.mca.domain")
                .persistenceUnit("rdsMcaEntityManager")
                .build();
    }

    @Bean(value = "rdsMcaTransactionManager")
    public PlatformTransactionManager transactionManager(@Qualifier("rdsMcaEntityManagerFactory")EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
