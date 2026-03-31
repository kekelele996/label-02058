package com.campus.logistics.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    
    /**
     * JWT密钥，生产环境必须通过配置文件或环境变量设置
     * 环境变量: JWT_SECRET
     */
    @NotBlank(message = "JWT密钥不能为空，请在配置文件或环境变量中设置jwt.secret")
    private String secret;
    
    /**
     * JWT过期时间（毫秒），默认24小时
     * 环境变量: JWT_EXPIRATION
     */
    @Positive(message = "JWT过期时间必须为正数")
    private long expiration = 86400000L;
}
