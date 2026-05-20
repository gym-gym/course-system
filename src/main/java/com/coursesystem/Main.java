package com.coursesystem;

import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.EnrollmentRepository;
import com.coursesystem.repository.StudentRepository;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.StudentService;
import com.coursesystem.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();
        EnrollmentRepository enrollmentRepo = new EnrollmentRepository();

        StudentService studentService = new StudentService(studentRepo, enrollmentRepo);
        CourseService courseService = new CourseService(courseRepo, enrollmentRepo);

        ConsoleUI ui = new ConsoleUI(studentService, courseService);
        ui.start();
    }
}
