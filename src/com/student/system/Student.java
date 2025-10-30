package com.student.system;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Student implements Serializable, Comparable<Student> {
    private static final long serialVersionUID = 1L;

    private String studentId;
    private String name;
    private String email;
    private LocalDate dob;
    private String phone;
    private String address;
    private LocalDate enrollmentDate;
    private Map<String, Grade> grades;

    public Student(String studentId, String name, String email, LocalDate dob,
                   String phone, String address) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.dob = dob;
        this.phone = phone;
        this.address = address;
        this.enrollmentDate = LocalDate.now();
        this.grades = new HashMap<>();
    }

    public void addGrade(String courseId, String courseName, double marks, int credits) {
        grades.put(courseId, new Grade(courseId, courseName, marks, credits));
    }

    public double calculateGPA() {
        if (grades.isEmpty()) return 0.0;

        double totalPoints = 0.0;
        int totalCredits = 0;

        for (Grade grade : grades.values()) {
            totalPoints += grade.getGradePoint() * grade.getCredits();
            totalCredits += grade.getCredits();
        }

        return totalCredits > 0 ? totalPoints / totalCredits : 0.0;
    }

    public int getAge() {
        return Period.between(dob, LocalDate.now()).getYears();
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDob() { return dob; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public Map<String, Grade> getGrades() { return grades; }

    @Override
    public int compareTo(Student other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return studentId.equals(student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Email: %s | GPA: %.2f",
                studentId, name, email, calculateGPA());
    }
}