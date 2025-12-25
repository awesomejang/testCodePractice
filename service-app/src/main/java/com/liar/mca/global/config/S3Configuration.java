package com.liar.mca.global.config;

import com.liar.mca.global.properties.LiarS3Properties;
import com.tam.jung.LiarS3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@RequiredArgsConstructor
@Configuration
public class S3Configuration {
    private final LiarS3Properties s3Properties;

    @Bean
    public LiarS3Service s3Service() {
        return new LiarS3Service(s3Properties.toConfig());
    }
}
