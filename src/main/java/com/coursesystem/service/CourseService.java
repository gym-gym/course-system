package com.coursesystem.service;

import com.coursesystem.model.Course;
import com.coursesystem.model.Enrollment;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.EnrollmentRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CourseService {
    private final CourseRepository courseRepo;
    private final EnrollmentRepository enrollmentRepo;

    public CourseService(CourseRepository courseRepo, EnrollmentRepository enrollmentRepo) {
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    public Course addCourse(String id, String name, String teacher, int credits, int maxStudents, String semester) {
        if (courseRepo.existsById(id)) {
            throw new IllegalArgumentException("课程号 " + id + " 已存在");
        }
        Course course = new Course(id, name, teacher, credits, maxStudents, semester);
        courseRepo.save(course);
        return course;
    }

    public List<Course> listAll() {
        return courseRepo.findAll();
    }

    public Optional<Course> findById(String id) {
        return courseRepo.findById(id);
    }

    public void updateCourse(String id, String name, String teacher, int credits, int maxStudents, String semester) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在: " + id));
        if (maxStudents < course.getCurrentStudents()) {
            throw new IllegalArgumentException("最大人数不能小于当前已选人数(" + course.getCurrentStudents() + ")");
        }
        course.setName(name);
        course.setTeacher(teacher);
        course.setCredits(credits);
        course.setMaxStudents(maxStudents);
        course.setSemester(semester);
        courseRepo.save(course);
    }

    public void deleteCourse(String id) {
        if (!courseRepo.existsById(id)) {
            throw new IllegalArgumentException("课程不存在: " + id);
        }
        // 同时删除该课程的所有选课记录
        enrollmentRepo.deleteByCourseId(id);
        courseRepo.deleteById(id);
    }

    public void enrollStudent(String studentId, String courseId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在: " + courseId));

        if (enrollmentRepo.findByStudentAndCourse(studentId, courseId).isPresent()) {
            throw new IllegalStateException("该学生已选过此课程");
        }

        if (!course.hasCapacity()) {
            throw new IllegalStateException("课程已满，无法选课");
        }

        course.incrementStudents();
        courseRepo.save(course);

        Enrollment enrollment = new Enrollment(studentId, courseId, LocalDate.now());
        enrollmentRepo.save(enrollment);
    }

    public void dropCourse(String studentId, String courseId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在: " + courseId));

        Enrollment enrollment = enrollmentRepo.findByStudentAndCourse(studentId, courseId)
                .orElseThrow(() -> new IllegalStateException("该学生未选此课程"));

        // 如果已有成绩，则不允许退课
        if (enrollment.isGraded()) {
            throw new IllegalStateException("该课程已录入成绩，无法退课");
        }

        course.decrementStudents();
        courseRepo.save(course);

        enrollmentRepo.delete(studentId, courseId);
    }

    public void setGrade(String studentId, String courseId, double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("成绩必须在 0-100 之间");
        }

        Enrollment enrollment = enrollmentRepo.findByStudentAndCourse(studentId, courseId)
                .orElseThrow(() -> new IllegalStateException("该学生未选此课程"));

        enrollment.setScore(score);
        enrollmentRepo.save(enrollment);
    }

    public List<Enrollment> getCourseEnrollments(String courseId) {
        return enrollmentRepo.findByCourseId(courseId);
    }

    public int getEnrollmentCount(String courseId) {
        return enrollmentRepo.countByCourseId(courseId);
    }
}
