package com.coursesystem.model;

import java.time.LocalDate;
import java.util.Objects;

public class Enrollment {
    private String studentId;
    private String courseId;
    private LocalDate enrollmentDate;
    private Double score; // null 表示未录入成绩

    public Enrollment() {}

    public Enrollment(String studentId, String courseId, LocalDate enrollmentDate) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
        this.score = null;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public boolean isGraded() {
        return score != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment)) return false;
        Enrollment e = (Enrollment) o;
        return Objects.equals(studentId, e.studentId) && Objects.equals(courseId, e.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseId);
    }

    @Override
    public String toString() {
        String gradeInfo = isGraded() ? String.format("成绩: %.1f", score) : "未录入";
        return String.format("学号: %s | 课程号: %s | 选课日期: %s | %s",
                studentId, courseId, enrollmentDate, gradeInfo);
    }
}
