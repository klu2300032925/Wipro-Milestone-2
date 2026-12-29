package com.wipro.rest;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @GetMapping
    public Collection<Student> all() { return students.values(); }

    @GetMapping("/{id}")
    public Student one(@PathVariable Long id) {
        Student s = students.get(id);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        return s;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody Student student) {
        student.setStudentId(sequence.incrementAndGet());
        students.put(student.getStudentId(), student);
        return student;
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @RequestBody Student student) {
        one(id);
        student.setStudentId(id);
        students.put(id, student);
        return student;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        one(id);
        students.remove(id);
    }
}
