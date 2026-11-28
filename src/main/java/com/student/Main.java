package com.student;

import com.student.dao.StudentDAO;
import com.student.dao.StudentDAOImpl;
import com.student.exception.StudentNotFoundException;
import com.student.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        StudentDAO dao;
        try {
            dao = new StudentDAOImpl();
            System.out.println("Connected to database.");
        } catch (Exception e) {
            System.out.println("Could not connect: " + e.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: addStudent(dao); break;
                    case 2: showAll(dao.getAllStudents(), "ALL STUDENTS"); break;
                    case 3: searchById(dao); break;
                    case 4: updateStudent(dao); break;
                    case 5: deleteStudent(dao); break;
                    case 6: searchByName(dao); break;
                    case 7: sortedByName(dao); break;
                    case 8: courseReport(dao); break;
                    case 9: importCsv(dao); break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Try 0-9.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search student by ID");
        System.out.println("4. Update student");
        System.out.println("5. Delete student");
        System.out.println("6. Search student by name");
        System.out.println("7. View sorted by name");
        System.out.println("8. Students per course (report)");
        System.out.println("9. Import students from CSV");
        System.out.println("0. Exit");
    }

    // ---------- CHECKS ----------
    // true if this ID is already in the database
    static boolean idExists(StudentDAO dao, int id) throws Exception {
        try {
            dao.getStudentById(id);
            return true;
        } catch (StudentNotFoundException e) {
            return false;
        }
    }

    // true if same name, email, phone and course already exist
    static boolean isDuplicate(StudentDAO dao, String name, String email,
                               String phone, String course) throws Exception {
        for (Student s : dao.getAllStudents()) {
            if (s.getName().equalsIgnoreCase(name)
                    && s.getEmail().equalsIgnoreCase(email)
                    && s.getPhone().equals(phone)
                    && s.getCourse().equalsIgnoreCase(course)) {
                return true;
            }
        }
        return false;
    }

    // ---------- 1. ADD ----------
    static void addStudent(StudentDAO dao) throws Exception {
        int id = readInt("Enter student ID: ");
        if (idExists(dao, id)) {
            System.out.println("ID already used. Try another ID.");
            return;
        }

        String name = readLine("Name: ");
        String email = readEmail("Email: ", false);
        String phone = readPhone("Phone (10 digits): ", false);
        String course = readLine("Course: ");

        if (isDuplicate(dao, name, email, phone, course)) {
            System.out.println("Duplicate student! This student already exists.");
            return;
        }

        Student s = new Student(id, name, email, phone, course);
        dao.addStudent(s);
        System.out.println("Student added with ID " + s.getId());
    }

    // ---------- 3. SEARCH BY ID ----------
    static void searchById(StudentDAO dao) throws Exception {
        int id = readInt("Enter student ID: ");
        try {
            Student s = dao.getStudentById(id);
            printHeader();
            System.out.println(s);
        } catch (StudentNotFoundException e) {
            System.out.println("Student is not there.");
        }
    }

    // ---------- 4. UPDATE ----------
    static void updateStudent(StudentDAO dao) throws Exception {
        int id = readInt("Student ID to update: ");
        Student s = dao.getStudentById(id);
        System.out.println("Press Enter to keep the old value.");

        String v = readLine("Name [" + s.getName() + "]: ");
        if (!v.isEmpty()) s.setName(v);

        v = readEmail("Email [" + s.getEmail() + "]: ", true);
        if (!v.isEmpty()) s.setEmail(v);

        v = readPhone("Phone [" + s.getPhone() + "]: ", true);
        if (!v.isEmpty()) s.setPhone(v);

        v = readLine("Course [" + s.getCourse() + "]: ");
        if (!v.isEmpty()) s.setCourse(v);

        dao.updateStudent(s);
        System.out.println("Student updated.");
    }

    // ---------- 5. DELETE ----------
    static void deleteStudent(StudentDAO dao) throws Exception {
        int id = readInt("Student ID to delete: ");
        String sure = readLine("Are you sure? (y/n): ");
        if (sure.equalsIgnoreCase("y")) {
            dao.deleteStudent(id);
            System.out.println("Student deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ---------- 6. SEARCH BY NAME ----------
    static void searchByName(StudentDAO dao) throws Exception {
        String key = readLine("Enter name to search: ");
        List<Student> result = dao.searchByName(key);
        if (result.isEmpty()) {
            System.out.println("Student is not there.");
        } else {
            showAll(result, "SEARCH RESULTS");
        }
    }

    // ---------- 7. SORT BY NAME ----------
    static void sortedByName(StudentDAO dao) throws Exception {
        List<Student> list = dao.getAllStudents();
        list.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        showAll(list, "STUDENTS SORTED BY NAME");
    }

    // ---------- 8. REPORT ----------
    static void courseReport(StudentDAO dao) throws Exception {
        Map<String, Integer> counts = new TreeMap<>();
        for (Student s : dao.getAllStudents()) {
            counts.merge(s.getCourse(), 1, Integer::sum);
        }
        System.out.println("\n--- STUDENTS PER COURSE ---");
        if (counts.isEmpty()) System.out.println("No records.");
        for (String course : counts.keySet()) {
            System.out.println(course + " : " + counts.get(course));
        }
    }

    // ---------- 9. CSV IMPORT ----------
    // CSV columns: id,name,email,phone,course
    static void importCsv(StudentDAO dao) {
        String filePath = readLine("Enter CSV file path: ");
        CsvImporter.importFromCsv(dao, filePath);
    }

    // ---------- PRINT HELPERS ----------
    static void showAll(List<Student> list, String title) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        printHeader();
        for (Student s : list) {
            System.out.println(s);
        }
        System.out.println("Total: " + list.size());
    }

    static void printHeader() {
        System.out.println(String.format("%-4s %-20s %-28s %-12s %-15s",
                "ID", "NAME", "EMAIL", "PHONE", "COURSE"));
    }

    // ---------- INPUT HELPERS ----------
    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // asks again until the email has @ and a dot
    static String readEmail(String prompt, boolean allowBlank) {
        while (true) {
            String v = readLine(prompt);
            if (allowBlank && v.isEmpty()) return v;
            if (v.contains("@") && v.contains(".") && !v.contains(" ")) return v;
            System.out.println("Error: Invalid email. Try again.");
        }
    }

    // asks again until the phone has exactly 10 digits
    static String readPhone(String prompt, boolean allowBlank) {
        while (true) {
            String v = readLine(prompt);
            if (allowBlank && v.isEmpty()) return v;
            if (v.length() == 10 && v.matches("[0-9]+")) return v;
            System.out.println("Error: Phone must be exactly 10 digits. Try again.");
        }
    }

    // asks again until a number is typed
    static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}