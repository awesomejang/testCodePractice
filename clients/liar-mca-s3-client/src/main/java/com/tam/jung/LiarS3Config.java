package com.tam.jung;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LiarS3Config {
    private String accessKey;
    private String secretKey;
    private String bucket;
    private String region;
    private String cdn;
    private String rootKeyPath;
}
