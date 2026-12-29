package com.wipro.mono.course;

import com.wipro.mono.department.DepartmentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private final CourseRepository repository;
    private final DepartmentRepository departmentRepository;

    public CourseController(CourseRepository repository, DepartmentRepository departmentRepository) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping
    public List<Course> all() { return repository.findAll(); }

    @PostMapping
    public Course add(@RequestBody Course item) {
        if (item.getDepartmentId() == null || !departmentRepository.existsById(item.getDepartmentId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found");
        item.setId(null);
        return repository.save(item);
    }
}
