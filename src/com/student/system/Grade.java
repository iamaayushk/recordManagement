package com.student.system;

import java.io.Serializable;

public class Grade implements Serializable {
    private static final long serialVersionUID = 1L;

    private String courseId;
    private String courseName;
    private double marks;
    private int credits;

    public Grade(String courseId, String courseName, double marks, int credits) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.marks = marks;
        this.credits = credits;
    }

    public double getGradePoint() {
        if (marks >= 90) return 4.0;
        else if (marks >= 80) return 3.7;
        else if (marks >= 70) return 3.3;
        else if (marks >= 60) return 3.0;
        else if (marks >= 50) return 2.7;
        else if (marks >= 40) return 2.0;
        else return 0.0;
    }

    public String getLetterGrade() {
        if (marks >= 90) return "A+";
        else if (marks >= 80) return "A";
        else if (marks >= 70) return "B+";
        else if (marks >= 60) return "B";
        else if (marks >= 50) return "C";
        else if (marks >= 40) return "D";
        else return "F";
    }

    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public double getMarks() { return marks; }
    public int getCredits() { return credits; }

    @Override
    public String toString() {
        return String.format("%s (%s): %.1f%% - %s (%.1f GP)",
                courseName, courseId, marks, getLetterGrade(), getGradePoint());
    }
}