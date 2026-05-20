package com.coursesystem.repository;

import com.coursesystem.model.Enrollment;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EnrollmentRepository {
    private static final String FILE_NAME = "enrollments.json";
    private List<Enrollment> enrollments;

    public EnrollmentRepository() {
        enrollments = JsonDataStore.readList(FILE_NAME, new TypeReference<List<Enrollment>>() {});
    }

    public List<Enrollment> findAll() {
        return enrollments;
    }

    public List<Enrollment> findByStudentId(String studentId) {
        return enrollments.stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<Enrollment> findByCourseId(String courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    public Optional<Enrollment> findByStudentAndCourse(String studentId, String courseId) {
        return enrollments.stream()
                .filter(e -> e.getStudentId().equals(studentId) && e.getCourseId().equals(courseId))
                .findFirst();
    }

    public void save(Enrollment enrollment) {
        Optional<Enrollment> existing = findByStudentAndCourse(enrollment.getStudentId(), enrollment.getCourseId());
        if (existing.isPresent()) {
            int idx = enrollments.indexOf(existing.get());
            enrollments.set(idx, enrollment);
        } else {
            enrollments.add(enrollment);
        }
        persist();
    }

    public boolean delete(String studentId, String courseId) {
        boolean removed = enrollments.removeIf(
                e -> e.getStudentId().equals(studentId) && e.getCourseId().equals(courseId)
        );
        if (removed) {
            persist();
        }
        return removed;
    }

    public void deleteByStudentId(String studentId) {
        enrollments.removeIf(e -> e.getStudentId().equals(studentId));
        persist();
    }

    public void deleteByCourseId(String courseId) {
        enrollments.removeIf(e -> e.getCourseId().equals(courseId));
        persist();
    }

    public int countByCourseId(String courseId) {
        return (int) enrollments.stream()
                .filter(e -> e.getCourseId().equals(courseId))
                .count();
    }

    private void persist() {
        JsonDataStore.writeList(FILE_NAME, enrollments);
    }
}
