package com.wipro.mono.department;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/departments")
public class DepartmentController {
    private final DepartmentRepository repository;

    public DepartmentController(DepartmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Department> all() { return repository.findAll(); }

    @PostMapping
    public Department add(@RequestBody Department item) {
        item.setId(null);
        return repository.save(item);
    }
}
