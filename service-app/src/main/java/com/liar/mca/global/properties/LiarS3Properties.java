package com.liar.mca.global.properties;

import com.tam.jung.LiarS3Config;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "s3.liar")
@Getter
@Setter
public class LiarS3Properties {
    private String accessKey;
    private String secretKey;
    private String bucket;
    private String region;
    private String cdn;
    private String rootKeyPath;

    public LiarS3Config toConfig() {
        return new LiarS3Config(accessKey, secretKey, bucket, region, cdn, rootKeyPath);
    }
}
