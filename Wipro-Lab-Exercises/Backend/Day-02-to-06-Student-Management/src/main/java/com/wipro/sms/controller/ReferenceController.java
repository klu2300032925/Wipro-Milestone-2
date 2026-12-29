package com.wipro.sms.controller;

import com.wipro.sms.entity.*;
import com.wipro.sms.repository.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReferenceController {
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public ReferenceController(DepartmentRepository departments, CourseRepository courses) {
        this.departments = departments; this.courses = courses;
    }

    @GetMapping("/departments")
    public List<Department> departments() { return departments.findAll(); }

    @PostMapping("/departments")
    public Department addDepartment(@RequestBody Department d) { return departments.save(d); }

    @GetMapping("/courses")
    public List<Course> courses() { return courses.findAll(); }

    @PostMapping("/courses")
    public Course addCourse(@RequestBody Course c) { return courses.save(c); }
}
