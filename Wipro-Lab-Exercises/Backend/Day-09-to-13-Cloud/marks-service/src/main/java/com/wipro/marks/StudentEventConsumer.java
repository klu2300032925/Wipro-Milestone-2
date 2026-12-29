package com.wipro.marks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StudentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);
    private final MarksService service;
    private final ObjectMapper mapper;

    public StudentEventConsumer(MarksService service, ObjectMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "student-events")
    public void receive(String message) throws JsonProcessingException {
        log.info("Received student registration event: {}", message);
        Marks marks = new Marks();
        marks.setStudentId(mapper.readTree(message).get("id").asLong());
        service.create(marks);
    }
}
