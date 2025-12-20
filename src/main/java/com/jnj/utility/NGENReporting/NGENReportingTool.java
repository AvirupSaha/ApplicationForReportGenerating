package com.jnj.utility.NGENReporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication(scanBasePackages = "com.jnj.utility.NGENReporting")
public class NGENReportingTool extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(NGENReportingTool.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(NGENReportingTool.class, args);
    }
}

