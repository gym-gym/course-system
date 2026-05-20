package com.coursesystem.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class Student {
    private String id;
    private String name;
    private String gender;
    private int age;
    private String major;
    private int enrollmentYear;

    public Student() {}

    public Student(String id, String name, String gender, int age, String major, int enrollmentYear) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.major = major;
        this.enrollmentYear = enrollmentYear;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public int getEnrollmentYear() { return enrollmentYear; }
    public void setEnrollmentYear(int enrollmentYear) { this.enrollmentYear = enrollmentYear; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student s = (Student) o;
        return Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("学号: %s | 姓名: %s | 性别: %s | 年龄: %d | 专业: %s | 入学年份: %d",
                id, name, gender, age, major, enrollmentYear);
    }
}
