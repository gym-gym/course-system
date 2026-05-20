package com.coursesystem.service;

import com.coursesystem.model.Enrollment;
import com.coursesystem.model.Student;
import com.coursesystem.repository.EnrollmentRepository;
import com.coursesystem.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollmentRepo;

    public StudentService(StudentRepository studentRepo, EnrollmentRepository enrollmentRepo) {
        this.studentRepo = studentRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    public Student addStudent(String id, String name, String gender, int age, String major, int year) {
        if (studentRepo.existsById(id)) {
            throw new IllegalArgumentException("学号 " + id + " 已存在");
        }
        Student student = new Student(id, name, gender, age, major, year);
        studentRepo.save(student);
        return student;
    }

    public List<Student> listAll() {
        return studentRepo.findAll();
    }

    public Optional<Student> findById(String id) {
        return studentRepo.findById(id);
    }

    public void updateStudent(String id, String name, String gender, int age, String major, int year) {
        Student student = studentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));
        student.setName(name);
        student.setGender(gender);
        student.setAge(age);
        student.setMajor(major);
        student.setEnrollmentYear(year);
        studentRepo.save(student);
    }

    public void deleteStudent(String id) {
        if (!studentRepo.existsById(id)) {
            throw new IllegalArgumentException("学生不存在: " + id);
        }
        // 同时删除该学生的所有选课记录
        enrollmentRepo.deleteByStudentId(id);
        studentRepo.deleteById(id);
    }

    public List<Enrollment> getStudentEnrollments(String studentId) {
        return enrollmentRepo.findByStudentId(studentId);
    }
}
