package com.wipro.mono.student;

import com.wipro.mono.department.DepartmentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentRepository repository;
    private final DepartmentRepository departmentRepository;

    public StudentController(StudentRepository repository, DepartmentRepository departmentRepository) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping
    public List<Student> all() { return repository.findAll(); }

    @PostMapping
    public Student add(@RequestBody Student item) {
        if (item.getDepartmentId() == null || !departmentRepository.existsById(item.getDepartmentId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found");
        item.setId(null);
        return repository.save(item);
    }
}
