package com.student;

import com.student.dao.StudentDAO;
import com.student.model.Student;

import java.io.BufferedReader;
import java.io.FileReader;

public class CsvImporter {

    // CSV columns: id,name,email,phone,course
    public static void importFromCsv(StudentDAO dao, String filePath) {
        filePath = filePath.replace("\"", "").trim(); // remove quotes
        int success = 0;
        int failed = 0;
        int row = 1; // heading is row 1

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // skip the heading line
            String line;
            while ((line = br.readLine()) != null) {
                row++;
                if (line.trim().isEmpty()) continue;
                try {
                    String[] p = line.split(",");
                    if (p.length != 5) {
                        throw new Exception("needs 5 values: id,name,email,phone,course");
                    }
                    int id = Integer.parseInt(p[0].trim());
                    String name = p[1].trim();
                    String email = p[2].trim();
                    String phone = p[3].trim();
                    String course = p[4].trim();

                    Student s = new Student(id, name, email, phone, course);

                    // check 1: same ID
                    if (Main.idExists(dao, id)) {
                        throw new Exception("ID already used");
                    }
                    // check 2: same name, email, phone and course
                    if (Main.isDuplicate(dao, name, email, phone, course)) {
                        throw new Exception("Duplicate student");
                    }

                    dao.addStudent(s);
                    success++;
                } catch (Exception e) {
                    failed++;
                    System.out.println("Row " + row + " failed: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read file: " + e.getMessage());
            return;
        }
        System.out.println("Import finished. Added: " + success + ", Failed: " + failed);
    }
}