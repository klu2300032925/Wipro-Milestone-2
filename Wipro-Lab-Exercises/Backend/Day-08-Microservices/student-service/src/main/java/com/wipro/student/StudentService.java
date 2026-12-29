package com.wipro.student;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) { this.repository = repository; }

    public List<Student> findAll() { return repository.findAll(); }

    public Student findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    public Student create(Student item) {
        item.setId(null);
        return repository.save(item);
    }

    public Student update(Long id, Student item) {
        findById(id);
        item.setId(id);
        return repository.save(item);
    }

    public void delete(Long id) { repository.delete(findById(id)); }
}
