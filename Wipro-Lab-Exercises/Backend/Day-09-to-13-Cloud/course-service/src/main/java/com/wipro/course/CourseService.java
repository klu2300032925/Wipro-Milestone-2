package com.wipro.course;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository repository;

    public CourseService(CourseRepository repository) { this.repository = repository; }

    public List<Course> findAll() { return repository.findAll(); }

    public Course findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    public Course create(Course item) {
        item.setId(null);
        return repository.save(item);
    }

    public Course update(Long id, Course item) {
        findById(id);
        item.setId(id);
        return repository.save(item);
    }

    public void delete(Long id) { repository.delete(findById(id)); }
}
