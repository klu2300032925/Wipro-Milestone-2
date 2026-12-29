package com.wipro.marks;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class MarksStudentController {
    private final MarksService service;
    private final StudentClient client;

    public MarksStudentController(MarksService service, StudentClient client) {
        this.service = service;
        this.client = client;
    }

    @GetMapping("/marks/{id}/student")
    public Map<String, Object> student(@PathVariable Long id) { return client.student(service.findById(id).getStudentId()); }
}
