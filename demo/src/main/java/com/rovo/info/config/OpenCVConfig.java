package com.rovo.info.config;

import nu.pattern.OpenCV;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenCVConfig {

    @PostConstruct
    public void loadOpenCV() {

        OpenCV.loadLocally();

        System.out.println("OpenCV loaded successfully");

    }

}
