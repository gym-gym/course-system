package com.coursesystem.model;

import java.util.Objects;

public class Course {
    private String id;
    private String name;
    private String teacher;
    private int credits;
    private int maxStudents;
    private int currentStudents;
    private String semester;

    public Course() {}

    public Course(String id, String name, String teacher, int credits, int maxStudents, String semester) {
        this.id = id;
        this.name = name;
        this.teacher = teacher;
        this.credits = credits;
        this.maxStudents = maxStudents;
        this.currentStudents = 0;
        this.semester = semester;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public int getMaxStudents() { return maxStudents; }
    public void setMaxStudents(int maxStudents) { this.maxStudents = maxStudents; }

    public int getCurrentStudents() { return currentStudents; }
    public void setCurrentStudents(int currentStudents) { this.currentStudents = currentStudents; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public boolean hasCapacity() {
        return currentStudents < maxStudents;
    }

    public void incrementStudents() {
        if (hasCapacity()) {
            currentStudents++;
        }
    }

    public void decrementStudents() {
        if (currentStudents > 0) {
            currentStudents--;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course c = (Course) o;
        return Objects.equals(id, c.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("课程号: %s | 课程名: %s | 教师: %s | 学分: %d | 容量: %d/%d | 学期: %s",
                id, name, teacher, credits, currentStudents, maxStudents, semester);
    }
}
