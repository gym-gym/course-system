package com.coursesystem.repository;

import com.coursesystem.model.Student;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Optional;

public class StudentRepository {
    private static final String FILE_NAME = "students.json";
    private List<Student> students;

    public StudentRepository() {
        students = JsonDataStore.readList(FILE_NAME, new TypeReference<List<Student>>() {});
    }

    public List<Student> findAll() {
        return students;
    }

    public Optional<Student> findById(String id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    public void save(Student student) {
        Optional<Student> existing = findById(student.getId());
        if (existing.isPresent()) {
            int idx = students.indexOf(existing.get());
            students.set(idx, student);
        } else {
            students.add(student);
        }
        persist();
    }

    public boolean deleteById(String id) {
        boolean removed = students.removeIf(s -> s.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    public boolean existsById(String id) {
        return findById(id).isPresent();
    }

    private void persist() {
        JsonDataStore.writeList(FILE_NAME, students);
    }
}
