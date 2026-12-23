package ch.sthomas.sonar.protocol.ws.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.DeserializationFeature;

@Configuration
@ComponentScan(basePackages = "ch.sthomas.sonar.protocol")
public class WsBaseConfig {

    static {
        StaticSpringDocConfig.setDefaultConfig();
    }

    /** Jackson 3 ignores unknown JSON fields by default; keep rejecting them. */
    @Bean
    JsonMapperBuilderCustomizer rejectUnknownProperties() {
        return builder -> builder.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }
}
