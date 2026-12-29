package com.wipro.student;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repository;

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public StudentService(StudentRepository repository, KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.repository = repository;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public List<Student> findAll() { return repository.findAll(); }

    public Student findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    public Student create(Student item) {
        item.setId(null);
        Student saved = repository.save(item);
        publish(saved);
        return saved;
    }

    private void publish(Student student) {
        try {
            kafka.send("student-events", mapper.writeValueAsString(student));
            log.info("Event sent for student {}", student.getId());
        } catch (JsonProcessingException | RuntimeException e) {
            log.warn("Kafka event not sent: {}", e.getMessage());
        }
    }

    public Student update(Long id, Student item) {
        findById(id);
        item.setId(id);
        return repository.save(item);
    }

    public void delete(Long id) { repository.delete(findById(id)); }
}
