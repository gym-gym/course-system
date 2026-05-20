package com.coursesystem.ui;

import com.coursesystem.model.Course;
import com.coursesystem.model.Enrollment;
import com.coursesystem.model.Student;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.StudentService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner = new Scanner(System.in, "UTF-8");
    private final StudentService studentService;
    private final CourseService courseService;

    public ConsoleUI(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
    }

    public void start() {
        printBanner();
        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": studentMenu(); break;
                case "2": courseMenu(); break;
                case "3": enrollmentMenu(); break;
                case "0":
                    System.out.println("\n感谢使用学生选课管理系统，再见！");
                    return;
                default: System.out.println("无效选项，请重新输入。");
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║        学生选课管理系统 v1.0          ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("┌──────────── 主 菜 单 ────────────┐");
        System.out.println("│  1. 学生管理                      │");
        System.out.println("│  2. 课程管理                      │");
        System.out.println("│  3. 选课管理                      │");
        System.out.println("│  0. 退出系统                      │");
        System.out.println("└───────────────────────────────────┘");
        System.out.print("请选择: ");
    }

    // ==================== 学生管理 ====================

    private void studentMenu() {
        while (true) {
            System.out.println();
            System.out.println("┌──────────── 学生管理 ────────────┐");
            System.out.println("│  1. 添加学生                      │");
            System.out.println("│  2. 查看所有学生                   │");
            System.out.println("│  3. 查找学生                      │");
            System.out.println("│  4. 修改学生信息                   │");
            System.out.println("│  5. 删除学生                      │");
            System.out.println("│  0. 返回主菜单                    │");
            System.out.println("└───────────────────────────────────┘");
            System.out.print("请选择: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": listStudents(); break;
                case "3": findStudent(); break;
                case "4": updateStudent(); break;
                case "5": deleteStudent(); break;
                case "0": return;
                default: System.out.println("无效选项，请重新输入。");
            }
        }
    }

    private void addStudent() {
        System.out.println("\n--- 添加学生 ---");
        try {
            System.out.print("学号: ");
            String id = scanner.nextLine().trim();
            System.out.print("姓名: ");
            String name = scanner.nextLine().trim();
            System.out.print("性别: ");
            String gender = scanner.nextLine().trim();
            System.out.print("年龄: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("专业: ");
            String major = scanner.nextLine().trim();
            System.out.print("入学年份: ");
            int year = Integer.parseInt(scanner.nextLine().trim());

            studentService.addStudent(id, name, gender, age, major, year);
            System.out.println("✓ 学生添加成功！");
        } catch (NumberFormatException e) {
            System.out.println("✗ 年龄和入学年份必须是数字");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void listStudents() {
        System.out.println("\n--- 学生列表 ---");
        List<Student> students = studentService.listAll();
        if (students.isEmpty()) {
            System.out.println("暂无学生记录。");
            return;
        }
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("共 " + students.size() + " 名学生");
    }

    private void findStudent() {
        System.out.print("\n请输入学号: ");
        String id = scanner.nextLine().trim();
        Optional<Student> optStudent = studentService.findById(id);
        if (optStudent.isPresent()) {
            Student s = optStudent.get();
            System.out.println("\n--- 学生信息 ---");
            System.out.println(s);
            System.out.println("\n--- 选课记录 ---");
            List<Enrollment> enrollments = studentService.getStudentEnrollments(id);
            if (enrollments.isEmpty()) {
                System.out.println("该学生尚未选课。");
            } else {
                for (Enrollment e : enrollments) {
                    String courseName = courseService.findById(e.getCourseId())
                            .map(Course::getName)
                            .orElse("未知课程");
                    System.out.printf("%s | 课程: %s%n", e, courseName);
                }
            }
        } else {
            System.out.println("未找到该学生。");
        }
    }

    private void updateStudent() {
        System.out.println("\n--- 修改学生信息 ---");
        System.out.print("请输入要修改的学号: ");
        String id = scanner.nextLine().trim();
        try {
            Student existing = studentService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));

            System.out.print("姓名 [" + existing.getName() + "]: ");
            String name = scanner.nextLine().trim();
            name = name.isEmpty() ? existing.getName() : name;

            System.out.print("性别 [" + existing.getGender() + "]: ");
            String gender = scanner.nextLine().trim();
            gender = gender.isEmpty() ? existing.getGender() : gender;

            System.out.print("年龄 [" + existing.getAge() + "]: ");
            String ageStr = scanner.nextLine().trim();
            int age = ageStr.isEmpty() ? existing.getAge() : Integer.parseInt(ageStr);

            System.out.print("专业 [" + existing.getMajor() + "]: ");
            String major = scanner.nextLine().trim();
            major = major.isEmpty() ? existing.getMajor() : major;

            System.out.print("入学年份 [" + existing.getEnrollmentYear() + "]: ");
            String yearStr = scanner.nextLine().trim();
            int year = yearStr.isEmpty() ? existing.getEnrollmentYear() : Integer.parseInt(yearStr);

            studentService.updateStudent(id, name, gender, age, major, year);
            System.out.println("✓ 学生信息修改成功！");
        } catch (NumberFormatException e) {
            System.out.println("✗ 年龄和入学年份必须是数字");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void deleteStudent() {
        System.out.println("\n--- 删除学生 ---");
        System.out.print("请输入要删除的学号: ");
        String id = scanner.nextLine().trim();
        try {
            studentService.deleteStudent(id);
            System.out.println("✓ 学生及相关选课记录已删除！");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    // ==================== 课程管理 ====================

    private void courseMenu() {
        while (true) {
            System.out.println();
            System.out.println("┌──────────── 课程管理 ────────────┐");
            System.out.println("│  1. 添加课程                      │");
            System.out.println("│  2. 查看所有课程                   │");
            System.out.println("│  3. 查找课程                      │");
            System.out.println("│  4. 修改课程信息                   │");
            System.out.println("│  5. 删除课程                      │");
            System.out.println("│  0. 返回主菜单                    │");
            System.out.println("└───────────────────────────────────┘");
            System.out.print("请选择: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addCourse(); break;
                case "2": listCourses(); break;
                case "3": findCourse(); break;
                case "4": updateCourse(); break;
                case "5": deleteCourse(); break;
                case "0": return;
                default: System.out.println("无效选项，请重新输入。");
            }
        }
    }

    private void addCourse() {
        System.out.println("\n--- 添加课程 ---");
        try {
            System.out.print("课程号: ");
            String id = scanner.nextLine().trim();
            System.out.print("课程名: ");
            String name = scanner.nextLine().trim();
            System.out.print("授课教师: ");
            String teacher = scanner.nextLine().trim();
            System.out.print("学分: ");
            int credits = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("最大人数: ");
            int maxStudents = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("学期 (如 2026秋): ");
            String semester = scanner.nextLine().trim();

            courseService.addCourse(id, name, teacher, credits, maxStudents, semester);
            System.out.println("✓ 课程添加成功！");
        } catch (NumberFormatException e) {
            System.out.println("✗ 学分和最大人数必须是数字");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void listCourses() {
        System.out.println("\n--- 课程列表 ---");
        List<Course> courses = courseService.listAll();
        if (courses.isEmpty()) {
            System.out.println("暂无课程记录。");
            return;
        }
        for (Course c : courses) {
            System.out.println(c);
        }
        System.out.println("共 " + courses.size() + " 门课程");
    }

    private void findCourse() {
        System.out.print("\n请输入课程号: ");
        String id = scanner.nextLine().trim();
        Optional<Course> optCourse = courseService.findById(id);
        if (optCourse.isPresent()) {
            Course c = optCourse.get();
            System.out.println("\n--- 课程信息 ---");
            System.out.println(c);
            System.out.println("\n--- 选课学生 ---");
            List<Enrollment> enrollments = courseService.getCourseEnrollments(id);
            if (enrollments.isEmpty()) {
                System.out.println("暂无学生选此课程。");
            } else {
                for (Enrollment e : enrollments) {
                    String studentName = studentService.findById(e.getStudentId())
                            .map(Student::getName)
                            .orElse("未知学生");
                    String gradeInfo = e.isGraded() ? String.format("%.1f分", e.getScore()) : "未录入";
                    System.out.printf("学号: %s | 姓名: %s | 选课日期: %s | 成绩: %s%n",
                            e.getStudentId(), studentName, e.getEnrollmentDate(), gradeInfo);
                }
            }
        } else {
            System.out.println("未找到该课程。");
        }
    }

    private void updateCourse() {
        System.out.println("\n--- 修改课程信息 ---");
        System.out.print("请输入要修改的课程号: ");
        String id = scanner.nextLine().trim();
        try {
            Course existing = courseService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("课程不存在: " + id));

            System.out.print("课程名 [" + existing.getName() + "]: ");
            String name = scanner.nextLine().trim();
            name = name.isEmpty() ? existing.getName() : name;

            System.out.print("授课教师 [" + existing.getTeacher() + "]: ");
            String teacher = scanner.nextLine().trim();
            teacher = teacher.isEmpty() ? existing.getTeacher() : teacher;

            System.out.print("学分 [" + existing.getCredits() + "]: ");
            String creditsStr = scanner.nextLine().trim();
            int credits = creditsStr.isEmpty() ? existing.getCredits() : Integer.parseInt(creditsStr);

            System.out.print("最大人数 [" + existing.getMaxStudents() + "]: ");
            String maxStr = scanner.nextLine().trim();
            int maxStudents = maxStr.isEmpty() ? existing.getMaxStudents() : Integer.parseInt(maxStr);

            System.out.print("学期 [" + existing.getSemester() + "]: ");
            String semester = scanner.nextLine().trim();
            semester = semester.isEmpty() ? existing.getSemester() : semester;

            courseService.updateCourse(id, name, teacher, credits, maxStudents, semester);
            System.out.println("✓ 课程信息修改成功！");
        } catch (NumberFormatException e) {
            System.out.println("✗ 学分和最大人数必须是数字");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void deleteCourse() {
        System.out.println("\n--- 删除课程 ---");
        System.out.print("请输入要删除的课程号: ");
        String id = scanner.nextLine().trim();
        try {
            courseService.deleteCourse(id);
            System.out.println("✓ 课程及相关选课记录已删除！");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    // ==================== 选课管理 ====================

    private void enrollmentMenu() {
        while (true) {
            System.out.println();
            System.out.println("┌──────────── 选课管理 ────────────┐");
            System.out.println("│  1. 学生选课                      │");
            System.out.println("│  2. 退选课程                      │");
            System.out.println("│  3. 查看学生选课列表               │");
            System.out.println("│  4. 查看课程选课学生               │");
            System.out.println("│  5. 录入成绩                      │");
            System.out.println("│  0. 返回主菜单                    │");
            System.out.println("└───────────────────────────────────┘");
            System.out.print("请选择: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": enrollCourse(); break;
                case "2": dropCourse(); break;
                case "3": listStudentEnrollments(); break;
                case "4": listCourseEnrollments(); break;
                case "5": setGrade(); break;
                case "0": return;
                default: System.out.println("无效选项，请重新输入。");
            }
        }
    }

    private void enrollCourse() {
        System.out.println("\n--- 学生选课 ---");
        try {
            System.out.print("学号: ");
            String studentId = scanner.nextLine().trim();
            System.out.print("课程号: ");
            String courseId = scanner.nextLine().trim();
            courseService.enrollStudent(studentId, courseId);
            System.out.println("✓ 选课成功！");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void dropCourse() {
        System.out.println("\n--- 退选课程 ---");
        try {
            System.out.print("学号: ");
            String studentId = scanner.nextLine().trim();
            System.out.print("课程号: ");
            String courseId = scanner.nextLine().trim();
            courseService.dropCourse(studentId, courseId);
            System.out.println("✓ 退课成功！");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void listStudentEnrollments() {
        System.out.print("\n请输入学号: ");
        String studentId = scanner.nextLine().trim();
        if (!studentService.findById(studentId).isPresent()) {
            System.out.println("学生不存在。");
            return;
        }
        List<Enrollment> enrollments = studentService.getStudentEnrollments(studentId);
        if (enrollments.isEmpty()) {
            System.out.println("该学生尚未选课。");
            return;
        }
        System.out.println("\n--- 选课列表 ---");
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            Course course = courseService.findById(e.getCourseId()).orElse(null);
            if (course != null) {
                totalCredits += course.getCredits();
                String gradeInfo = e.isGraded() ? String.format("%.1f分", e.getScore()) : "未录入";
                System.out.printf("%s (%s) | 教师: %s | 学分: %d | 成绩: %s%n",
                        course.getName(), course.getId(), course.getTeacher(),
                        course.getCredits(), gradeInfo);
            }
        }
        System.out.println("共 " + enrollments.size() + " 门课，总学分: " + totalCredits);
    }

    private void listCourseEnrollments() {
        System.out.print("\n请输入课程号: ");
        String courseId = scanner.nextLine().trim();
        if (!courseService.findById(courseId).isPresent()) {
            System.out.println("课程不存在。");
            return;
        }
        List<Enrollment> enrollments = courseService.getCourseEnrollments(courseId);
        if (enrollments.isEmpty()) {
            System.out.println("暂无学生选此课程。");
            return;
        }
        System.out.println("\n--- 选课学生列表 ---");
        for (Enrollment e : enrollments) {
            Student student = studentService.findById(e.getStudentId()).orElse(null);
            if (student != null) {
                String gradeInfo = e.isGraded() ? String.format("%.1f分", e.getScore()) : "未录入";
                System.out.printf("%s (%s) | 专业: %s | 成绩: %s%n",
                        student.getName(), student.getId(), student.getMajor(), gradeInfo);
            }
        }
        System.out.println("共 " + enrollments.size() + " 人");
    }

    private void setGrade() {
        System.out.println("\n--- 录入成绩 ---");
        try {
            System.out.print("学号: ");
            String studentId = scanner.nextLine().trim();
            System.out.print("课程号: ");
            String courseId = scanner.nextLine().trim();
            System.out.print("成绩 (0-100): ");
            double score = Double.parseDouble(scanner.nextLine().trim());
            courseService.setGrade(studentId, courseId, score);
            System.out.println("✓ 成绩录入成功！");
        } catch (NumberFormatException e) {
            System.out.println("✗ 成绩必须是数字");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }
}
