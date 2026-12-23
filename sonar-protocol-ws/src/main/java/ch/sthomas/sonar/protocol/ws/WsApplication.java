package ch.sthomas.sonar.protocol.ws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorMvcAutoConfiguration;

@SpringBootApplication(
        scanBasePackages = {"ch.sthomas.sonar.protocol.ws"},
        exclude = {ErrorMvcAutoConfiguration.class})
@ConfigurationPropertiesScan("ch.sthomas.sonar.protocol")
public class WsApplication {

    public static void main(final String[] args) {
        SpringApplication.run(WsApplication.class, args);
    }
}
