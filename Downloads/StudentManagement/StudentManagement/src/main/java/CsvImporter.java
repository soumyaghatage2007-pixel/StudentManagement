

import com.student.dao.StudentDAO;
import com.student.model.Student;

import java.io.BufferedReader;
import java.io.FileReader;

public class CsvImporter {

    public static void importFromCsv(StudentDAO dao, String filePath) {
        int success = 0;
        int failed = 0;
        int rowNumber = 1; // heading is row 1

        // remove quotes if the path was copied from Windows "Copy as path"
        filePath = filePath.replace("\"", "").trim();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // skip the heading line
            String line;

            while ((line = br.readLine()) != null) {
                rowNumber++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] p = line.split(",");
                    if (p.length != 4) {
                        throw new Exception("needs 4 values: name,email,phone,course");
                    }
                    // Student constructor checks the data (email, phone, etc.)
                    Student s = new Student(p[0].trim(), p[1].trim(),
                                            p[2].trim(), p[3].trim());
                    dao.addStudent(s);
                    success++;
                } catch (Exception e) {
                    failed++;
                    System.out.println("Row " + rowNumber + " failed: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read file: " + e.getMessage());
            return;
        }

        System.out.println("Import finished. Added: " + success + ", Failed: " + failed);
    }
}