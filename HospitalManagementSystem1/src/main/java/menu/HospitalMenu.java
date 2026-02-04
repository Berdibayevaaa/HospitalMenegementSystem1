package menu;

import database.MedicalStaffDAO;
import exception.InvalidInputException;
import model.Appointment;
import model.Doctor;
import model.MedicalStaff;
import model.Patient;

import java.util.List;
import java.util.Scanner;

public class HospitalMenu implements Menu {

    private final Scanner scanner = new Scanner(System.in);
    private final MedicalStaffDAO staffDao = new MedicalStaffDAO();

    @Override
    public void displayMenu() {
        System.out.println("HOSPITAL MANAGEMENT");
        System.out.println("1. Add Doctor");
        System.out.println("2. Add Patient");
        System.out.println("3. View All Staff");
        System.out.println("4. View Doctors Only");
        System.out.println("5. View Patients Only");
        System.out.println("6. Update Staff (by ID)");
        System.out.println("7. Delete Staff (by ID)");
        System.out.println("8. Search Staff by Name (ILIKE)");
        System.out.println("9. Search Staff by Age Range (BETWEEN)");
        System.out.println("10. Search Staff by Min Age (>=)");
        System.out.println("11. Polymorphism ");
        System.out.println("12. Appointment "); //  без DAO
        System.out.println("0. Exit");
        System.out.println("==================================================");
    }

    @Override
    public void run() {
        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> addDoctor();
                    case 2 -> addPatient();
                    case 3 -> printStaff(staffDao.getAllStaff());
                    case 4 -> printStaff(staffDao.getDoctorsOnly());
                    case 5 -> printStaff(staffDao.getPatientsOnly());
                    case 6 -> updateStaff();
                    case 7 -> deleteStaff();
                    case 8 -> searchStaffByName();
                    case 9 -> searchStaffByAgeRange();
                    case 10 -> searchStaffByMinAge();
                    case 11 -> polymorphismDemo();
                    case 12 -> appointmentDemo();
                    case 0 -> running = false;
                    default -> throw new InvalidInputException("Invalid menu choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a number!");
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void addDoctor() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.print("Address: ");
        String address = scanner.nextLine();
        System.out.print("Specialization: ");
        String spec = scanner.nextLine();

        Doctor d = new Doctor(0, name, age, address, spec);
        int newId = staffDao.insertDoctor(d);
        System.out.println(newId > 0 ? "Doctor inserted with ID=" + newId : " Insert failed");
    }

    private void addPatient() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.print("Address: ");
        String address = scanner.nextLine();
        System.out.print("Medical history: ");
        String hist = scanner.nextLine();

        Patient p = new Patient(0, name, age, address, hist);
        int newId = staffDao.insertPatient(p);
        System.out.println(newId > 0 ? " Patient inserted with ID=" + newId : " Insert failed");
    }

    private void updateStaff() {
        System.out.print("Enter Staff ID to update: ");
        int id = Integer.parseInt(scanner.nextLine());

        MedicalStaff current = staffDao.getById(id);
        if (current == null) {
            System.out.println(" Staff not found");
            return;
        }

        System.out.println("Current: " + current.getRole() + " | ID=" + current.getId() +
                " | " + current.getName() + " | age=" + current.getAge() +
                " | address=" + current.getAddress());

        System.out.print("New name (Enter to keep): ");
        String newName = scanner.nextLine().trim();
        if (newName.isEmpty()) newName = current.getName();

        System.out.print("New age (Enter to keep): ");
        String ageStr = scanner.nextLine().trim();
        int newAge = ageStr.isEmpty() ? current.getAge() : Integer.parseInt(ageStr);

        System.out.print("New address (Enter to keep): ");
        String newAddress = scanner.nextLine().trim();
        if (newAddress.isEmpty()) newAddress = current.getAddress();

        boolean ok;
        if (current instanceof Doctor) {
            Doctor cd = (Doctor) current;
            System.out.print("New specialization (Enter to keep): ");
            String spec = scanner.nextLine().trim();
            if (spec.isEmpty()) spec = cd.getSpecialization();
            ok = staffDao.updateDoctor(id, new Doctor(id, newName, newAge, newAddress, spec));
        } else {
            Patient cp = (Patient) current;
            System.out.print("New medical history (Enter to keep): ");
            String hist = scanner.nextLine().trim();
            if (hist.isEmpty()) hist = cp.getMedicalHistory();
            ok = staffDao.updatePatient(id, new Patient(id, newName, newAge, newAddress, hist));
        }

        System.out.println(ok ? " Updated!" : " Update failed!");
    }

    private void deleteStaff() {
        System.out.print("Enter Staff ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        MedicalStaff s = staffDao.getById(id);
        if (s == null) {
            System.out.println(" Staff not found");
            return;
        }

        System.out.println("To delete: " + s.getRole() + " | ID=" + s.getId() + " | " + s.getName());
        System.out.print("Confirm delete? (yes/no): ");
        String confirm = scanner.nextLine();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("❌ Deletion cancelled");
            return;
        }

        boolean ok = staffDao.deleteStaff(id);
        System.out.println(ok ? " Deleted!" : " Delete failed!");
    }

    private void searchStaffByName() {
        System.out.print("Enter name part: ");
        String part = scanner.nextLine();
        printStaff(staffDao.searchByName(part));
    }

    private void searchStaffByAgeRange() {
        System.out.print("Min age: ");
        int min = Integer.parseInt(scanner.nextLine());
        System.out.print("Max age: ");
        int max = Integer.parseInt(scanner.nextLine());
        printStaff(staffDao.searchByAgeRange(min, max));
    }

    private void searchStaffByMinAge() {
        System.out.print("Min age: ");
        int min = Integer.parseInt(scanner.nextLine());
        printStaff(staffDao.searchByMinAge(min));
    }

    private void polymorphismDemo() {
        List<MedicalStaff> list = staffDao.getAllStaff();
        System.out.println("\n--- Polymorphism Demo: work() ---");
        for (MedicalStaff s : list) s.work();
    }

    private void appointmentDemo() {
        System.out.println("\n--- Appointment OOP Demo ---");
        Appointment a = new Appointment(1, "John Doe", "Dr. Smith", "2026-02-10");
        System.out.println("Created: " + a);

        a.reschedule("2026-02-15");
        System.out.println("After reschedule: " + a);

        a.cancel();
        System.out.println("After cancel: " + a);
    }

    private void printStaff(List<MedicalStaff> list) {
        if (list.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        for (MedicalStaff s : list) {
            System.out.println(s.getRole() + " | ID=" + s.getId() + " | " + s.getName() + " | age=" + s.getAge());
        }
    }
}
