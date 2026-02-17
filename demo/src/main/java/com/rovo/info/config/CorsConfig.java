//package com.rovo.info.config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.*;
//
//@Configuration
//public class CorsConfig implements WebMvcConfigurer {
//
//    @Override
//    public void addCorsMappings(CorsRegistry registry) {
//
//        registry.addMapping("/api/**")
//
//                .allowedOrigins(
//                        "http://localhost:5173",
//                        "http://127.0.0.1:5173",
//                        "http://localhost:3000",
//                        "https://yourusername.github.io",
//                        "http://192.168.1.50:5173",
//                        "https://sonantal-tensing-benny.ngrok-free.dev"
//                )
//
//                .allowedMethods(
//                        "GET",
//                        "POST",
//                        "PUT",
//                        "DELETE",
//                        "OPTIONS"
//                )
//
//                .allowedHeaders("*")
//
//                .exposedHeaders("*")
//
//                .allowCredentials(true)
//
//                .maxAge(3600);
//    }
//}

package com.rovo.info.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/api/**")
                .allowedOriginPatterns(
                        "*"
                )
                .allowedMethods(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
                .allowedHeaders("*")
                .exposedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);

    }
}

