package com.student.studentManagement.service;

import com.student.studentManagement.exception.DuplicateStudentException;
import com.student.studentManagement.exception.StudentNotFoundException;
import com.student.studentManagement.model.Student;
import com.student.studentManagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student addStudent(Student student) {
        student.setId(null); // the database creates the id
        checkForDuplicates(student, null);
        return studentRepository.save(student);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentByAdmissionNo(String admissionNo) {
        return studentRepository.findByAdmissionNo(admissionNo)
                .orElseThrow(() ->
                        new StudentNotFoundException("Student not found with admission no: " + admissionNo)
                );
    }

    @Override
    public void deleteStudentById(Long id) {
        studentRepository.delete(findById(id));
    }

    @Override
    public Student updateStudent(Long id, Student student) {
        Student existing = findById(id);
        checkForDuplicates(student, id);

        existing.setName(student.getName());
        existing.setAdmissionNo(student.getAdmissionNo());
        existing.setEmail(student.getEmail());
        existing.setDepartment(student.getDepartment());
        existing.setYear(student.getYear());
        return studentRepository.save(existing);
    }

    @Override
    public List<Student> searchStudents(String keyword, String department, Integer year) {
        return studentRepository.search(emptyToNull(keyword), emptyToNull(department), year);
    }

    private Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    // Admission number and email belong to one student only.
    // currentId is the student being edited, or null for a new student.
    private void checkForDuplicates(Student student, Long currentId) {
        studentRepository.findByAdmissionNo(student.getAdmissionNo())
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new DuplicateStudentException("admissionNo", "This admission number is already used");
                });
        studentRepository.findByEmail(student.getEmail())
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new DuplicateStudentException("email", "This email is already used");
                });
    }

    private String emptyToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }
}
