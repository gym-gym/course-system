package com.coursesystem.service;

import com.coursesystem.model.Course;
import com.coursesystem.model.Enrollment;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.EnrollmentRepository;
import com.coursesystem.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CourseServiceTest {
    private CourseService courseService;
    private StudentService studentService;
    private CourseRepository courseRepo;
    private EnrollmentRepository enrollmentRepo;
    private StudentRepository studentRepo;

    @BeforeEach
    void setUp() {
        deleteDataFiles();
        studentRepo = new StudentRepository();
        courseRepo = new CourseRepository();
        enrollmentRepo = new EnrollmentRepository();
        studentService = new StudentService(studentRepo, enrollmentRepo);
        courseService = new CourseService(courseRepo, enrollmentRepo);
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
    void testAddCourse() {
        Course c = courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");
        assertNotNull(c);
        assertEquals("Java程序设计", c.getName());
        assertEquals(0, c.getCurrentStudents());
    }

    @Test
    void testAddDuplicateCourse() {
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");
        assertThrows(IllegalArgumentException.class, () ->
                courseService.addCourse("C001", "Python", "李老师", 2, 25, "2026秋"));
    }

    @Test
    void testEnrollStudent() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 2, "2026秋");

        courseService.enrollStudent("S001", "C001");
        Course course = courseService.findById("C001").get();
        assertEquals(1, course.getCurrentStudents());
    }

    @Test
    void testEnrollStudentFull() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        studentService.addStudent("S002", "李四", "女", 21, "数学", 2022);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 1, "2026秋");

        courseService.enrollStudent("S001", "C001");
        assertThrows(IllegalStateException.class, () ->
                courseService.enrollStudent("S002", "C001"));
    }

    @Test
    void testDropCourse() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");

        courseService.enrollStudent("S001", "C001");
        courseService.dropCourse("S001", "C001");

        Course course = courseService.findById("C001").get();
        assertEquals(0, course.getCurrentStudents());
    }

    @Test
    void testDropCourseWithGrade() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");

        courseService.enrollStudent("S001", "C001");
        courseService.setGrade("S001", "C001", 85);

        assertThrows(IllegalStateException.class, () ->
                courseService.dropCourse("S001", "C001"));
    }

    @Test
    void testSetGrade() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");
        courseService.enrollStudent("S001", "C001");

        courseService.setGrade("S001", "C001", 95.5);

        List<Enrollment> enrollments = courseService.getCourseEnrollments("C001");
        assertEquals(1, enrollments.size());
        assertEquals(95.5, enrollments.get(0).getScore());
    }

    @Test
    void testSetInvalidGrade() {
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");
        courseService.enrollStudent("S001", "C001");

        assertThrows(IllegalArgumentException.class, () ->
                courseService.setGrade("S001", "C001", 150));
        assertThrows(IllegalArgumentException.class, () ->
                courseService.setGrade("S001", "C001", -10));
    }

    @Test
    void testDeleteCourse() {
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 30, "2026秋");
        courseService.deleteCourse("C001");
        assertFalse(courseService.findById("C001").isPresent());
    }

    @Test
    void testUpdateCourseMaxStudentsValidation() {
        courseService.addCourse("C001", "Java程序设计", "王老师", 3, 5, "2026秋");
        studentService.addStudent("S001", "张三", "男", 20, "计算机科学", 2023);
        studentService.addStudent("S002", "李四", "女", 21, "数学", 2022);
        studentService.addStudent("S003", "王五", "男", 22, "物理", 2021);

        courseService.enrollStudent("S001", "C001");
        courseService.enrollStudent("S002", "C001");
        courseService.enrollStudent("S003", "C001");

        assertThrows(IllegalArgumentException.class, () ->
                courseService.updateCourse("C001", "Java程序设计", "王老师", 3, 2, "2026秋"));
    }
}
