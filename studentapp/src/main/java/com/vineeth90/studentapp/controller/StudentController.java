package com.vineeth90.studentapp.controller;

import com.vineeth90.studentapp.entity.Student;
import com.vineeth90.studentapp.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentRepository repo;

    public StudentController(StudentRepository repo) {
        this.repo = repo;
    }

    // ✅ 1) GET ALL
    @GetMapping
    public List<Student> getAllStudents() {
        return repo.findAll();
    }

    // ✅ 2) GET BY ID (SEARCH)
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    // ✅ 3) ADD
    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new RuntimeException("Name cannot be empty");
        }
        if (student.getDepartment() == null || student.getDepartment().trim().isEmpty()) {
            throw new RuntimeException("Department cannot be empty");
        }
        return repo.save(student);
    }

    // ✅ 4) UPDATE
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student newData) {
        Student s = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        s.setName(newData.getName());
        s.setDepartment(newData.getDepartment());
        s.setMarks(newData.getMarks());
        s.setAttendance(newData.getAttendance());

        return repo.save(s);
    }

    // ✅ 5) DELETE
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        repo.deleteById(id);
        return "Student deleted successfully";
    }

    // ===================== DASHBOARD STATS APIs =====================

    // ✅ Total Students
    @GetMapping("/stats/total")
    public long totalStudents() {
        return repo.count();
    }

    // ✅ Average Marks
    @GetMapping("/stats/avgMarks")
    public double averageMarks() {
        return repo.findAll()
                .stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);
    }

    // ✅ Eligible Count (Attendance >= 75)
    @GetMapping("/stats/eligible")
    public long eligibleCount() {
        return repo.findAll()
                .stream()
                .filter(s -> s.getAttendance() >= 75)
                .count();
    }
    @GetMapping("/top3")
    public List<Student> top3Students() {
        return repo.findAll()
                .stream()
                .sorted((a, b) -> b.getMarks() - a.getMarks())
                .limit(3)
                .toList();
    }
}