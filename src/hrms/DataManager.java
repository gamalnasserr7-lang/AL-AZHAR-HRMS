package hrms;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class DataManager {

    private static final String DATA_FILE = "hrms_data.ser";

    // Save the entire HRManager object graph to disk
    public static boolean saveData(HRManager manager) {
        if (manager == null) {
            return false;
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(manager);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving HRMS data: " + e.getMessage());
            return false;
        }
    }

    // Load HRManager from disk; returns null if file is missing or corrupted
    public static HRManager loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists() || !file.isFile()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (obj instanceof HRManager) {
                return (HRManager) obj;
            }
            return null;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Corrupted or incompatible data file: " + e.getMessage());
            return null;
        }
    }

    // Load saved data or initialize a fresh HRManager with sample data on first run
    public static HRManager loadOrInitialize() {
        HRManager loaded = loadData();
        if (loaded != null) {
            return loaded;
        }
        HRManager fresh = createSampleData();
        saveData(fresh);
        return fresh;
    }

    // Provides initial sample data so the system is immediately ready for testing & demo
    public static HRManager createSampleData() {
        HRManager hr = new HRManager();

        Company c1 = new Company(
                "COMP-001",
                "Al-Azhar Tech Solutions",
                "Nasr City, Cairo, Egypt",
                "01012345678",
                "info@azhartech.eg"
        );
        hr.addCompany(c1);

        Department d1 = new Department(
                "DEPT-001",
                "Software Engineering",
                "Core systems, desktop apps, and backend engineering",
                c1
        );
        Department d2 = new Department(
                "DEPT-002",
                "Human Resources",
                "Recruitment, payroll, and employee relations",
                c1
        );
        Department d3 = new Department(
                "DEPT-003",
                "Cybersecurity",
                "Network protection and security auditing",
                c1
        );
        hr.addDepartment(d1);
        hr.addDepartment(d2);
        hr.addDepartment(d3);

        Employee e1 = new Employee(
                "EMP-001",
                "Dr. Ahmed Mansour",
                "28501011234567",
                "01098765432",
                "ahmed.mansour@azhartech.eg",
                "Engineering Manager",
                28000.0,
                "2022-03-15",
                d1
        );
        Employee e2 = new Employee(
                "EMP-002",
                "Omar Khaled",
                "30105121234568",
                "01123456789",
                "omar.khaled@azhartech.eg",
                "Java Developer",
                16500.0,
                "2024-09-01",
                d1
        );
        e2.setManager(e1); // Reverse reference to direct manager

        Employee e3 = new Employee(
                "EMP-003",
                "Sara Ibrahim",
                "29807201234569",
                "01234567890",
                "sara.ibrahim@azhartech.eg",
                "HR Specialist",
                14000.0,
                "2023-11-10",
                d2
        );

        hr.addEmployee(e1);
        hr.addEmployee(e2);
        hr.addEmployee(e3);

        return hr;
    }

    public static String getDataFilePath() {
        return new File(DATA_FILE).getAbsolutePath();
    }
}
