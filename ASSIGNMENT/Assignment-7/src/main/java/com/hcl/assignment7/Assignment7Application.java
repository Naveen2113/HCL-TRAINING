package com.hcl.assignment7;

import com.hcl.assignment7.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class Assignment7Application {

    public static void main(String[] args) {
        SpringApplication.run(Assignment7Application.class, args);
    }
}
