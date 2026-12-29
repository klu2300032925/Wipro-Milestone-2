package com.wipro.sms.repository;

import com.wipro.sms.entity.Student;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(Double marks);
    boolean existsByEmail(String email);
    boolean existsByEmailAndStudentIdNot(String email, Long studentId);

    @Query("SELECT s FROM Student s WHERE s.marks BETWEEN :min AND :max ORDER BY s.marks DESC")
    List<Student> findInMarksRange(@Param("min") Double min, @Param("max") Double max);

    @Query("SELECT s FROM Student s WHERE LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Student> searchByName(@Param("keyword") String keyword);
}
