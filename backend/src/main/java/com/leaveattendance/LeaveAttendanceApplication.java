package com.leaveattendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class LeaveAttendanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeaveAttendanceApplication.class, args);
    }

    /**
     * Use Tomcat's NIO2 connector (Windows I/O Completion Ports) instead of the default
     * NIO connector. The default NIO connector's Selector relies on a loopback Unix-domain
     * socket "self-pipe" internally; on some locked-down Windows environments that self-pipe
     * fails to connect (AF_UNIX connect() blocked), preventing Tomcat from starting at all.
     * NIO2 avoids java.nio.channels.Selector entirely, sidestepping that failure.
     */
    @org.springframework.context.annotation.Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcatProtocolCustomizer() {
        return factory -> factory.setProtocol("org.apache.coyote.http11.Http11Nio2Protocol");
    }

    /**
     * Allow the Angular dev server (http://localhost:4200) to call this API during development.
     */
    @org.springframework.context.annotation.Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOriginPatterns("http://localhost:*")
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
