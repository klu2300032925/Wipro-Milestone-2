package com.wipro.sms;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.wipro.sms.entity.Student;
import com.wipro.sms.exception.StudentNotFoundException;
import com.wipro.sms.repository.*;
import com.wipro.sms.service.StudentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository students;
    @Mock DepartmentRepository departments;
    @Mock CourseRepository courses;
    @InjectMocks StudentService service;

    private Student sample() { return new Student("Asha", "CSE", "asha@example.com", 85.0); }

    @Test
    void createsStudent() {
        Student s = sample();
        when(students.save(s)).thenReturn(s);
        assertEquals("Asha", service.create(s).getStudentName());
        verify(students).save(s);
    }

    @Test
    void retrievesStudent() {
        when(students.findById(1L)).thenReturn(Optional.of(sample()));
        assertEquals("CSE", service.findById(1L).getDepartment());
    }

    @Test
    void throwsWhenStudentNotFound() {
        when(students.findById(9L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void deletesStudent() {
        when(students.findById(1L)).thenReturn(Optional.of(sample()));
        service.deleteById(1L);
        verify(students).deleteById(1L);
    }
}
