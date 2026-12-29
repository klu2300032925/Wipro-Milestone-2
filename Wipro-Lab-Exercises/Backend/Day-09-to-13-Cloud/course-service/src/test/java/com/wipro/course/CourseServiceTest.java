package com.wipro.course;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock CourseRepository repository;
    @InjectMocks CourseService service;

    @Test
    void findsExisting() {
        Course item = new Course();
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
