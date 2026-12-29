package com.wipro.sms.service;

import com.wipro.sms.entity.*;
import com.wipro.sms.exception.*;
import com.wipro.sms.repository.*;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public StudentService(StudentRepository students, DepartmentRepository departments, CourseRepository courses) {
        this.students = students; this.departments = departments; this.courses = courses;
    }

    public Student create(Student student) {
        checkMarks(student.getMarks());
        if (students.existsByEmail(student.getEmail()))
            throw new DuplicateStudentException("Student already exists with email " + student.getEmail());
        student.setStudentId(null);
        if (student.getAddress() != null) student.getAddress().setId(null);
        return students.save(student);
    }

    public List<Student> findAll() { return students.findAll(); }

    public Student findById(Long id) {
        return students.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found: " + id));
    }

    public Student update(Long id, Student input) {
        checkMarks(input.getMarks());
        Student s = findById(id);
        if (students.existsByEmailAndStudentIdNot(input.getEmail(), id))
            throw new DuplicateStudentException("Email already used: " + input.getEmail());
        s.setStudentName(input.getStudentName());
        s.setDepartment(input.getDepartment());
        s.setEmail(input.getEmail());
        s.setMarks(input.getMarks());
        if (input.getAddress() != null) {
            if (s.getAddress() == null) s.setAddress(new Address());
            s.getAddress().setStreet(input.getAddress().getStreet());
            s.getAddress().setCity(input.getAddress().getCity());
        }
        return students.save(s);
    }

    public void deleteById(Long id) {
        findById(id);
        students.deleteById(id);
    }

    public List<Student> byDepartment(String department) { return students.findByDepartment(department); }
    public List<Student> byName(String name) { return students.findByStudentName(name); }
    public List<Student> marksAbove(Double marks) { return students.findByMarksGreaterThan(marks); }
    public List<Student> marksRange(Double min, Double max) { return students.findInMarksRange(min, max); }
    public List<Student> search(String keyword) { return students.searchByName(keyword); }

    public Page<Student> page(int page, int size, String sortBy) {
        String field = "marks".equals(sortBy) ? "marks" : "studentName";
        return students.findAll(PageRequest.of(page, size, Sort.by(field)));
    }

    public Student assignDepartment(Long id, Long departmentId) {
        Student s = findById(id);
        s.setDepartmentEntity(departments.findById(departmentId)
            .orElseThrow(() -> new StudentNotFoundException("Department not found: " + departmentId)));
        return students.save(s);
    }

    public Student enroll(Long id, Long courseId) {
        Student s = findById(id);
        s.getCourses().add(courses.findById(courseId)
            .orElseThrow(() -> new StudentNotFoundException("Course not found: " + courseId)));
        return students.save(s);
    }

    private void checkMarks(Double marks) {
        if (marks == null || marks < 0 || marks > 100)
            throw new InvalidMarksException("Marks must be between 0 and 100");
    }
}
