package com.student.system;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StudentService {
    private Map<String, Student> studentMap;           // O(1) lookup by ID
    private Map<String, Student> sortedByName;         // TreeMap for sorted names
    private Set<String> emailSet;                      // For duplicate checking
    private Map<String, Course> courseMap;

    public StudentService() {
        this.studentMap = FileHandler.loadStudents();
        this.courseMap = FileHandler.loadCourses();
        this.sortedByName = new TreeMap<>();
        this.emailSet = new HashSet<>();

        // Populate sorted map and email set
        for (Student student : studentMap.values()) {
            sortedByName.put(student.getName().toLowerCase(), student);
            emailSet.add(student.getEmail().toLowerCase());
        }

        // Add some default courses if none exist
        if (courseMap.isEmpty()) {
            addDefaultCourses();
        }
    }

    private void addDefaultCourses() {
        courseMap.put("CS101", new Course("CS101", "Data Structures", 4, "Computer Science"));
        courseMap.put("CS102", new Course("CS102", "Algorithms", 4, "Computer Science"));
        courseMap.put("CS103", new Course("CS103", "Database Systems", 3, "Computer Science"));
        courseMap.put("MATH101", new Course("MATH101", "Calculus I", 3, "Mathematics"));
        courseMap.put("MATH102", new Course("MATH102", "Linear Algebra", 3, "Mathematics"));
        FileHandler.saveCourses(courseMap);
    }

    // Add student - O(1) average case
    public boolean addStudent(Student student) {
        if (studentMap.containsKey(student.getStudentId())) {
            System.out.println("✗ Student ID already exists!");
            return false;
        }

        if (emailSet.contains(student.getEmail().toLowerCase())) {
            System.out.println("✗ Email already registered!");
            return false;
        }

        studentMap.put(student.getStudentId(), student);
        sortedByName.put(student.getName().toLowerCase(), student);
        emailSet.add(student.getEmail().toLowerCase());
        return true;
    }

    // Find by ID - O(1)
    public Student findById(String id) {
        return studentMap.get(id);
    }

    // Search by name (partial match) - O(n)
    public List<Student> searchByName(String nameQuery) {
        String query = nameQuery.toLowerCase();
        List<Student> results = new ArrayList<>();

        for (Student student : studentMap.values()) {
            if (student.getName().toLowerCase().contains(query)) {
                results.add(student);
            }
        }
        return results;
    }

    // Get all students sorted by name - O(1) as TreeMap maintains order
    public List<Student> getAllStudentsSortedByName() {
        return new ArrayList<>(sortedByName.values());
    }

    // Sort by GPA using QuickSort - O(n log n) average
    public List<Student> sortByGPA() {
        List<Student> students = new ArrayList<>(studentMap.values());
        SortingAlgorithms.quickSort(students,
                Comparator.comparingDouble(Student::calculateGPA).reversed());
        return students;
    }

    // Get top N students by GPA using PriorityQueue - O(n log k)
    public List<Student> getTopStudentsByGPA(int n) {
        if (studentMap.isEmpty()) return new ArrayList<>();

        PriorityQueue<Student> pq = new PriorityQueue<>(
                Comparator.comparingDouble(Student::calculateGPA));

        for (Student student : studentMap.values()) {
            pq.offer(student);
            if (pq.size() > n) {
                pq.poll();
            }
        }

        List<Student> result = new ArrayList<>(pq);
        result.sort(Comparator.comparingDouble(Student::calculateGPA).reversed());
        return result;
    }

    // Update student
    public boolean updateStudent(String id, String name, String email, String phone, String address) {
        Student student = studentMap.get(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return false;
        }

        // Check if new email is already taken by another student
        if (!student.getEmail().equalsIgnoreCase(email) &&
                emailSet.contains(email.toLowerCase())) {
            System.out.println("✗ Email already in use!");
            return false;
        }

        // Remove old entries
        sortedByName.remove(student.getName().toLowerCase());
        emailSet.remove(student.getEmail().toLowerCase());

        // Update student
        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone);
        student.setAddress(address);

        // Add new entries
        sortedByName.put(name.toLowerCase(), student);
        emailSet.add(email.toLowerCase());

        return true;
    }

    // Delete student - O(1)
    public boolean deleteStudent(String id) {
        Student student = studentMap.remove(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return false;
        }

        sortedByName.remove(student.getName().toLowerCase());
        emailSet.remove(student.getEmail().toLowerCase());
        return true;
    }

    // Add grade to student
    public boolean addGrade(String studentId, String courseId, double marks) {
        Student student = findById(studentId);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return false;
        }

        Course course = courseMap.get(courseId);
        if (course == null) {
            System.out.println("✗ Course not found!");
            return false;
        }

        student.addGrade(courseId, course.getCourseName(), marks, course.getCredits());
        return true;
    }

    // Get all courses
    public List<Course> getAllCourses() {
        return new ArrayList<>(courseMap.values());
    }

    // Get student count
    public int getStudentCount() {
        return studentMap.size();
    }

    // Save data
    public void saveData() {
        FileHandler.saveStudents(studentMap);
        FileHandler.saveCourses(courseMap);
    }

    // Get statistics
    public void printStatistics() {
        if (studentMap.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }

        double avgGPA = studentMap.values().stream()
                .mapToDouble(Student::calculateGPA)
                .average()
                .orElse(0.0);

        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║        SYSTEM STATISTICS           ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.printf("║ Total Students: %-18d ║%n", studentMap.size());
        System.out.printf("║ Average GPA: %.2f                   ║%n", avgGPA);
        System.out.printf("║ Total Courses: %-19d ║%n", courseMap.size());
        System.out.println("╚════════════════════════════════════╝");
    }
}