package com.wipro.sms.controller;

import com.wipro.sms.entity.Student;
import com.wipro.sms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Student Management APIs")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) { this.service = service; }

    @Operation(summary = "Get all students")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping()
    public List<Student> all() { return service.findAll(); }

    @Operation(summary = "Get student by id")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success"), @ApiResponse(responseCode = "404", description = "Not found")})
    @GetMapping("/{id}")
    public Student one(@PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Create a student")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Created"), @ApiResponse(responseCode = "400", description = "Validation failed"), @ApiResponse(responseCode = "409", description = "Duplicate student")})
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody Student s) { return service.create(s); }

    @Operation(summary = "Update a student")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success"), @ApiResponse(responseCode = "400", description = "Validation failed"), @ApiResponse(responseCode = "404", description = "Not found"), @ApiResponse(responseCode = "409", description = "Duplicate student")})
    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student s) { return service.update(id, s); }

    @Operation(summary = "Delete a student")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Deleted"), @ApiResponse(responseCode = "404", description = "Not found")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.deleteById(id); }

    @Operation(summary = "Students of a department")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/department/{department}")
    public List<Student> byDepartment(@PathVariable String department) { return service.byDepartment(department); }

    @Operation(summary = "Students by name")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/name/{name}")
    public List<Student> byName(@PathVariable String name) { return service.byName(name); }

    @Operation(summary = "Students with marks above value")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/marks-above/{marks}")
    public List<Student> above(@PathVariable Double marks) { return service.marksAbove(marks); }

    @Operation(summary = "JPQL: marks range")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/marks-range")
    public List<Student> range(@RequestParam Double min, @RequestParam Double max) { return service.marksRange(min, max); }

    @Operation(summary = "JPQL: search by name")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/search")
    public List<Student> search(@RequestParam String keyword) { return service.search(keyword); }

    @Operation(summary = "Pagination; sortBy = studentName or marks")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success")})
    @GetMapping("/page")
    public Page<Student> page(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "studentName") String sortBy) { return service.page(page, size, sortBy); }

    @Operation(summary = "Assign department")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success"), @ApiResponse(responseCode = "404", description = "Not found")})
    @PutMapping("/{id}/department/{departmentId}")
    public Student assign(@PathVariable Long id, @PathVariable Long departmentId) { return service.assignDepartment(id, departmentId); }

    @Operation(summary = "Enroll in course")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Success"), @ApiResponse(responseCode = "404", description = "Not found")})
    @PutMapping("/{id}/courses/{courseId}")
    public Student enroll(@PathVariable Long id, @PathVariable Long courseId) { return service.enroll(id, courseId); }
}
