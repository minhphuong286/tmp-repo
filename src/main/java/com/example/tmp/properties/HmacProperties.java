package com.example.tmp.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "hmac")
public class HmacProperties {
    private String secretKey;
    private List<String> enabledPaths;
    private long timestampToleranceSeconds;
}
