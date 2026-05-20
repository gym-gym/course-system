package com.coursesystem.repository;

import com.coursesystem.model.Course;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Optional;

public class CourseRepository {
    private static final String FILE_NAME = "courses.json";
    private List<Course> courses;

    public CourseRepository() {
        courses = JsonDataStore.readList(FILE_NAME, new TypeReference<List<Course>>() {});
    }

    public List<Course> findAll() {
        return courses;
    }

    public Optional<Course> findById(String id) {
        return courses.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    public void save(Course course) {
        Optional<Course> existing = findById(course.getId());
        if (existing.isPresent()) {
            int idx = courses.indexOf(existing.get());
            courses.set(idx, course);
        } else {
            courses.add(course);
        }
        persist();
    }

    public boolean deleteById(String id) {
        boolean removed = courses.removeIf(c -> c.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    public boolean existsById(String id) {
        return findById(id).isPresent();
    }

    public void persist() {
        JsonDataStore.writeList(FILE_NAME, courses);
    }
}
