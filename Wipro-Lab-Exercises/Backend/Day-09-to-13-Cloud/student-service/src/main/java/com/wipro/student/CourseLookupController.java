package com.wipro.student;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CourseLookupController {
    private final CourseClient client;

    public CourseLookupController(CourseClient client) { this.client = client; }

    @GetMapping("/students/courses")
    @CircuitBreaker(name = "courseService", fallbackMethod = "fallback")
    public List<Map<String, Object>> courses() { return client.courses(); }

    public List<Map<String, Object>> fallback(Throwable error) {
        return List.of(Map.of("message", "Course service is unavailable. Please try later."));
    }
}
