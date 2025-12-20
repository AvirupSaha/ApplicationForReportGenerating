package com.avi.utility.AVIReporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication(scanBasePackages = "com.avi.utility.AVIReporting")
public class AVIReportingTool extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(AVIReportingTool.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(AVIReportingTool.class, args);
    }
}

