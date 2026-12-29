package com.wipro.marks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
    @Mock MarksRepository repository;
    @InjectMocks MarksService service;

    @Test
    void findsExisting() {
        Marks item = new Marks();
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
