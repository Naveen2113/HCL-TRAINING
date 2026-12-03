package student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console-based Student Record Application supporting add, display, and ID search.
 */
public class StudentApp {

    private final ArrayList<Student> students = new ArrayList<>();

    public boolean addStudent(Student student) {
        if (student == null || findStudentById(student.getId()).isPresent()) {
            return false;
        }
        students.add(student);
        return true;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Optional<Student> findStudentById(int id) {
        return students.stream()
                .filter(student -> student.getId() == id)
                .findFirst();
    }

    public static void main(String[] args) {
        StudentApp app = new StudentApp();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Student Record Application ===");
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleAddStudent(app, scanner);
                case "2" -> handleDisplayAll(app);
                case "3" -> handleSearchById(app, scanner);
                case "4" -> {
                    System.out.println("Exiting Student Record Application. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 1 to 4.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add Student");
        System.out.println("2. Display All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void handleAddStudent(StudentApp app, Scanner scanner) {
        try {
            System.out.print("Enter Student ID: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Student Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Enter Student Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Enter Marks (0-100): ");
            int marks = Integer.parseInt(scanner.nextLine().trim());

            Student student = new Student(id, name, email, marks);
            if (app.addStudent(student)) {
                System.out.println("Student added successfully: " + student);
            } else {
                System.out.println("A student with ID " + id + " already exists.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid numeric input. Student was not added.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation error: " + ex.getMessage());
        }
    }

    private static void handleDisplayAll(StudentApp app) {
        List<Student> all = app.getAllStudents();
        if (all.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        System.out.println("--- Student Records (" + all.size() + ") ---");
        all.forEach(System.out::println);
    }

    private static void handleSearchById(StudentApp app, Scanner scanner) {
        try {
            System.out.print("Enter Student ID to search: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            app.findStudentById(id).ifPresentOrElse(
                    student -> System.out.println("Student found: " + student),
                    () -> System.out.println("No student found with ID " + id + ".")
            );
        } catch (NumberFormatException ex) {
            System.out.println("Invalid Student ID format.");
        }
    }
}
