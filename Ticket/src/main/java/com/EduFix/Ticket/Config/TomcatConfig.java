package com.EduFix.Ticket.Config;

import org.springframework.boot.tomcat.reactive.TomcatReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TomcatConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatReactiveWebServerFactory> tomcatCustomizer() {
        return factory -> factory.addConnectorCustomizers(connector -> 
            connector.setProperty("maxLocaleCount", "50")
        );
    }
}