package com.student.studentManagement.controller;

import com.student.studentManagement.model.Student;
import com.student.studentManagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1️⃣ Add Student
    @PostMapping
    public ResponseEntity<Student> addStudent(@Valid @RequestBody Student student) {
        Student savedStudent = studentService.addStudent(student);
        return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
    }

    // 2️⃣ Get All Students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // 3️⃣ Get Student by Admission No (EXPLICIT PATH)
    @GetMapping("/admission/{admissionNo}")
    public ResponseEntity<Student> getStudentByAdmissionNo(
            @PathVariable String admissionNo) {
        return ResponseEntity.ok(
                studentService.getStudentByAdmissionNo(admissionNo)
        );
    }

    // 4️⃣ Delete Student by ID (EXPLICIT PATH)
    @DeleteMapping("/id/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudentById(id);
        return ResponseEntity.ok("Student deleted successfully");
    }

    // 5️⃣ Update Student by ID
    @PutMapping("/id/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    // 6️⃣ Search Students. Every filter is optional.
    // Example: /api/students/search?keyword=riya&department=CSE&year=3
    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(
                studentService.searchStudents(keyword, department, year)
        );
    }
}
