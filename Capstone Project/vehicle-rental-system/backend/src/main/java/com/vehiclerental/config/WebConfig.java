package com.vehiclerental.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.frontend.dir:../frontend}")
    private String frontendDir;

    @Value("${app.upload.dir:./uploads/vehicles}")
    private String uploadDir;

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String uploadUri = uploadPath.toUri().toString();
        if (!uploadUri.endsWith("/")) {
            uploadUri += "/";
        }
        registry.addResourceHandler("/uploads/vehicles/**")
                .addResourceLocations(uploadUri)
                .setCachePeriod(3600);

        Path resolvedFrontend = resolveFrontendPath();
        if (resolvedFrontend != null) {
            String frontendUri = resolvedFrontend.toUri().toString();
            if (!frontendUri.endsWith("/")) {
                frontendUri += "/";
            }
            registry.addResourceHandler("/**")
                    .addResourceLocations(frontendUri, "classpath:/static/")
                    .setCachePeriod(0);
        } else {
            registry.addResourceHandler("/**")
                    .addResourceLocations("classpath:/static/")
                    .setCachePeriod(0);
        }
    }

    private Path resolveFrontendPath() {
        Path[] candidates = new Path[] {
            Paths.get(frontendDir).toAbsolutePath().normalize(),
            Paths.get("frontend").toAbsolutePath().normalize(),
            Paths.get("..", "frontend").toAbsolutePath().normalize()
        };
        for (Path p : candidates) {
            if (Files.isDirectory(p) && Files.exists(p.resolve("index.html"))) {
                return p;
            }
        }
        return null;
    }
}
