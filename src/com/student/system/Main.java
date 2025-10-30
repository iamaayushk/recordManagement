import com.student.system.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static StudentService service = new StudentService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║   STUDENT RECORD MANAGEMENT SYSTEM                ║");
        System.out.println("║                                                   ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1: addStudent(); break;
                case 2: viewStudent(); break;
                case 3: updateStudent(); break;
                case 4: deleteStudent(); break;
                case 5: searchStudent(); break;
                case 6: listAllStudents(); break;
                case 7: addGrade(); break;
                case 8: viewStudentGrades(); break;
                case 9: topStudents(); break;
                case 10: viewCourses(); break;
                case 11: service.printStatistics(); break;
                case 12:
                    service.saveData();
                    System.out.println("\n✓ Thank you for using the system. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("✗ Invalid choice! Please try again.");
            }

            if (running) {
                System.out.print("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n" + "=".repeat(55));
        System.out.println("                    MAIN MENU");
        System.out.println("=".repeat(55));
        System.out.println("  1. Add Student");
        System.out.println("  2. View Student Details");
        System.out.println("  3. Update Student");
        System.out.println("  4. Delete Student");
        System.out.println("  5. Search Student by Name");
        System.out.println("  6. List All Students (Sorted)");
        System.out.println("  7. Add Grade to Student");
        System.out.println("  8. View Student Grades & GPA");
        System.out.println("  9. Top N Students by GPA");
        System.out.println(" 10. View All Courses");
        System.out.println(" 11. View Statistics");
        System.out.println(" 12. Save & Exit");
        System.out.println("=".repeat(55));
    }

    private static void addStudent() {
        System.out.println("\n>>> ADD NEW STUDENT <<<");

        String id = getInput("Student ID: ");
        if (!Validator.isValidStudentId(id)) {
            System.out.println("✗ Invalid Student ID!");
            return;
        }

        String name = getInput("Name: ");
        String email = getInput("Email: ");
        if (!Validator.isValidEmail(email)) {
            System.out.println("✗ Invalid email format!");
            return;
        }

        String phone = getInput("Phone (10 digits): ");
        if (!Validator.isValidPhone(phone)) {
            System.out.println("✗ Invalid phone number!");
            return;
        }

        System.out.print("Date of Birth (DD-MM-YYYY): ");
        LocalDate dob;
        try {
            dob = Validator.parseDate(scanner.nextLine());
        } catch (Exception e) {
            System.out.println("✗ Invalid date format!");
            return;
        }

        String address = getInput("Address: ");

        Student student = new Student(id, name, email, dob, phone, address);
        if (service.addStudent(student)) {
            System.out.println("✓ Student added successfully!");
        }
    }

    private static void viewStudent() {
        System.out.println("\n>>> VIEW STUDENT DETAILS <<<");
        String id = getInput("Enter Student ID: ");

        Student student = service.findById(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }

        printStudentDetails(student);
    }

    private static void updateStudent() {
        System.out.println("\n>>> UPDATE STUDENT <<<");
        String id = getInput("Enter Student ID: ");

        Student student = service.findById(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }

        System.out.println("Current details:");
        printStudentDetails(student);

        System.out.println("\nEnter new details (press Enter to keep current):");
        String name = getInputWithDefault("Name: ", student.getName());
        String email = getInputWithDefault("Email: ", student.getEmail());
        String phone = getInputWithDefault("Phone: ", student.getPhone());
        String address = getInputWithDefault("Address: ", student.getAddress());

        if (service.updateStudent(id, name, email, phone, address)) {
            System.out.println("✓ Student updated successfully!");
        }
    }

    private static void deleteStudent() {
        System.out.println("\n>>> DELETE STUDENT <<<");
        String id = getInput("Enter Student ID: ");

        Student student = service.findById(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }

        System.out.println("Are you sure you want to delete this student?");
        printStudentDetails(student);
        String confirm = getInput("Type 'YES' to confirm: ");

        if (confirm.equalsIgnoreCase("YES")) {
            if (service.deleteStudent(id)) {
                System.out.println("✓ Student deleted successfully!");
            }
        } else {
            System.out.println("✗ Deletion cancelled.");
        }
    }

    private static void searchStudent() {
        System.out.println("\n>>> SEARCH STUDENT BY NAME <<<");
        String query = getInput("Enter name (or part of name): ");

        List<Student> results = service.searchByName(query);
        if (results.isEmpty()) {
            System.out.println("✗ No students found!");
            return;
        }

        System.out.println("\n" + results.size() + " student(s) found:");
        System.out.println("-".repeat(90));
        for (Student student : results) {
            System.out.println(student);
        }
    }

    private static void listAllStudents() {
        System.out.println("\n>>> LIST ALL STUDENTS <<<");
        System.out.println("Sort by: 1. Name  2. GPA");
        int choice = getIntInput("Choice: ");

        List<Student> students;
        if (choice == 2) {
            students = service.sortByGPA();
            System.out.println("\nStudents sorted by GPA (Highest to Lowest):");
        } else {
            students = service.getAllStudentsSortedByName();
            System.out.println("\nStudents sorted by Name:");
        }

        if (students.isEmpty()) {
            System.out.println("✗ No students in the system!");
            return;
        }

        System.out.println("-".repeat(90));
        for (int i = 0; i < students.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, students.get(i));
        }
        System.out.println("-".repeat(90));
        System.out.println("Total: " + students.size() + " students");
    }

    private static void addGrade() {
        System.out.println("\n>>> ADD GRADE <<<");
        String studentId = getInput("Student ID: ");

        Student student = service.findById(studentId);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }

        System.out.println("Available Courses:");
        List<Course> courses = service.getAllCourses();
        for (int i = 0; i < courses.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, courses.get(i));
        }

        String courseId = getInput("\nCourse ID: ");
        double marks = getDoubleInput("Marks (0-100): ");

        if (!Validator.isValidMarks(marks)) {
            System.out.println("✗ Invalid marks! Must be between 0 and 100.");
            return;
        }

        if (service.addGrade(studentId, courseId, marks)) {
            System.out.println("✓ Grade added successfully!");
        }
    }

    private static void viewStudentGrades() {
        System.out.println("\n>>> VIEW STUDENT GRADES & GPA <<<");
        String id = getInput("Enter Student ID: ");

        Student student = service.findById(id);
        if (student == null) {
            System.out.println("✗ Student not found!");
            return;
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.println("Student: " + student.getName() + " (" + student.getStudentId() + ")");
        System.out.println("=".repeat(70));

        if (student.getGrades().isEmpty()) {
            System.out.println("No grades recorded yet.");
        } else {
            for (Grade grade : student.getGrades().values()) {
                System.out.println("  " + grade);
            }
            System.out.println("-".repeat(70));
            System.out.printf("  CUMULATIVE GPA: %.2f / 4.0%n", student.calculateGPA());
        }
        System.out.println("=".repeat(70));
    }

    private static void topStudents() {
        System.out.println("\n>>> TOP STUDENTS BY GPA <<<");
        int n = getIntInput("How many top students? ");

        List<Student> topStudents = service.getTopStudentsByGPA(n);
        if (topStudents.isEmpty()) {
            System.out.println("✗ No students in the system!");
            return;
        }

        System.out.println("\n" + "=".repeat(90));
        System.out.println("RANK | " + "STUDENT".toUpperCase());
        System.out.println("=".repeat(90));
        for (int i = 0; i < topStudents.size(); i++) {
            System.out.printf(" %2d  | %s%n", i + 1, topStudents.get(i));
        }
        System.out.println("=".repeat(90));
    }

    private static void viewCourses() {
        System.out.println("\n>>> AVAILABLE COURSES <<<");
        List<Course> courses = service.getAllCourses();

        if (courses.isEmpty()) {
            System.out.println("✗ No courses available!");
            return;
        }

        System.out.println("-".repeat(70));
        for (int i = 0; i < courses.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, courses.get(i));
        }
        System.out.println("-".repeat(70));
        System.out.println("Total: " + courses.size() + " courses");
    }

    private static void printStudentDetails(Student student) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("STUDENT DETAILS");
        System.out.println("=".repeat(70));
        System.out.println("Student ID      : " + student.getStudentId());
        System.out.println("Name            : " + student.getName());
        System.out.println("Email           : " + student.getEmail());
        System.out.println("Phone           : " + student.getPhone());
        System.out.println("Date of Birth   : " + student.getDob());
        System.out.println("Age             : " + student.getAge() + " years");
        System.out.println("Address         : " + student.getAddress());
        System.out.println("Enrollment Date : " + student.getEnrollmentDate());
        System.out.printf("Current GPA     : %.2f / 4.0%n", student.calculateGPA());
        System.out.println("Courses Taken   : " + student.getGrades().size());
        System.out.println("=".repeat(70));
    }

    private static String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String getInputWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt + "[" + defaultValue + "] ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a valid number!");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = Double.parseDouble(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a valid number!");
            }
        }
    }
}