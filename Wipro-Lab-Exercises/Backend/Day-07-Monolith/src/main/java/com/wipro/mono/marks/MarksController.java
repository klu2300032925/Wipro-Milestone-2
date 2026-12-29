package com.wipro.mono.marks;

import com.wipro.mono.student.StudentRepository;
import com.wipro.mono.course.CourseRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/marks")
public class MarksController {
    private final MarksRepository repository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public MarksController(MarksRepository repository, StudentRepository studentRepository, CourseRepository courseRepository) {
        this.repository = repository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<Marks> all() { return repository.findAll(); }

    @PostMapping
    public Marks add(@RequestBody Marks item) {
        if (item.getStudentId() == null || !studentRepository.existsById(item.getStudentId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student not found");
        if (item.getCourseId() == null || !courseRepository.existsById(item.getCourseId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course not found");
        item.setId(null);
        return repository.save(item);
    }
}
