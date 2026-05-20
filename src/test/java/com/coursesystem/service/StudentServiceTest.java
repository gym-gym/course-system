package com.coursesystem.service;

import com.coursesystem.model.Student;
import com.coursesystem.repository.EnrollmentRepository;
import com.coursesystem.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {
    private StudentService studentService;
    private StudentRepository studentRepo;
    private EnrollmentRepository enrollmentRepo;

    @BeforeEach
    void setUp() {
        deleteDataFiles();
        studentRepo = new StudentRepository();
        enrollmentRepo = new EnrollmentRepository();
        studentService = new StudentService(studentRepo, enrollmentRepo);
    }

    @AfterEach
    void tearDown() {
        deleteDataFiles();
    }

    private void deleteDataFiles() {
        File dir = new File("data");
        if (dir.exists()) {
            for (File f : dir.listFiles()) {
                f.delete();
            }
        }
    }

    @Test
    void testAddStudent() {
        Student s = studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        assertNotNull(s);
        assertEquals("张三", s.getName());
        assertEquals("S001", s.getId());
    }

    @Test
    void testAddDuplicateStudent() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        assertThrows(IllegalArgumentException.class, () ->
                studentService.addStudent("S001", "李四", "女", 21, "数学", 2022));
    }

    @Test
    void testListAll() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        studentService.addStudent("S002", "李四", "女", 21, "数学", 2022);
        List<Student> students = studentService.listAll();
        assertEquals(2, students.size());
    }

    @Test
    void testFindById() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        Optional<Student> found = studentService.findById("S001");
        assertTrue(found.isPresent());
        assertEquals("张三", found.get().getName());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<Student> found = studentService.findById("NONEXIST");
        assertFalse(found.isPresent());
    }

    @Test
    void testUpdateStudent() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        studentService.updateStudent("S001", "张三三", "男", 21, "软件工程", 2023);
        Student updated = studentService.findById("S001").get();
        assertEquals("张三三", updated.getName());
        assertEquals(21, updated.getAge());
        assertEquals("软件工程", updated.getMajor());
    }

    @Test
    void testDeleteStudent() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        studentService.deleteStudent("S001");
        assertFalse(studentService.findById("S001").isPresent());
    }

    @Test
    void testDeleteNonexistentStudent() {
        assertThrows(IllegalArgumentException.class, () ->
                studentService.deleteStudent("NONEXIST"));
    }
}
