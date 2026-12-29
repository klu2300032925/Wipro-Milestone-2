package com.wipro.student;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @Mock org.springframework.kafka.core.KafkaTemplate<String, String> kafka;
    @Spy com.fasterxml.jackson.databind.ObjectMapper mapper;
    @InjectMocks StudentService service;

    @Test
    void findsExisting() {
        Student item = new Student();
        when(repository.findById(1L)).thenReturn(Optional.of(item));
        assertSame(item, service.findById(1L));
        verify(repository).findById(1L);
    }

    @Test
    void throwsWhenMissing() {
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.findById(2L));
    }
}
