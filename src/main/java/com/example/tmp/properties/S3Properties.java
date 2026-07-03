package com.example.tmp.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cloud.aws")
@Getter
@Setter
public class S3Properties {
    String cloudAwsBucketName;

    String cloudAwsRegion;

    String cloudAwsAccessKey;

    String cloudAwsSecretKey;

}
