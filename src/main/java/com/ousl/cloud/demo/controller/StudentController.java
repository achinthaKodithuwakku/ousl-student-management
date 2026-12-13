package com.ousl.cloud.demo.controller;

import com.ousl.cloud.demo.entity.Student;
import com.ousl.cloud.demo.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // 1. CREATE (HTTP POST) -> 201 Created
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student request) {
        String email = normalizeEmail(request.getEmail());
        if (studentRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A student with email '" + email + "' already exists");
        }

        Student student = new Student(request.getName().trim(), email, request.getCourse().trim());
        Student saved = studentRepository.save(student);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // 2. READ ALL (GET -get all stu. ) -> 200 OK
    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // 3. READ BY ID (HTTP GET) -> 200 OK or 404 Not Found
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> notFound(id));
    }

    // 4. UPDATE (HTTP PUT) -> 200 OK or 404 Not Found
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student details) {
        Student student = studentRepository.findById(id).orElseThrow(() -> notFound(id));
        String email = normalizeEmail(details.getEmail());

        studentRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "A student with email '" + email + "' already exists");
                });

        student.setName(details.getName().trim());
        student.setEmail(email);
        student.setCourse(details.getCourse().trim());
        return ResponseEntity.ok(studentRepository.save(student));
    }

    // 5. DELETE (HTTP DELETE) -> 204 No Content or 404 Not Found
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            throw notFound(id);
        }
        studentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found with id: " + id);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
