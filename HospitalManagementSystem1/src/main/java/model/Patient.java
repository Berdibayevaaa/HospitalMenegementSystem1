package model;

public class Patient extends MedicalStaff implements Displayable {
    private String medicalHistory;

    public Patient(int id, String name, int age, String address, String medicalHistory) {
        super(id, name, age, address);
        setMedicalHistory(medicalHistory);
    }

    @Override
    public void work() {
        System.out.println("Patient " + name + " is receiving treatment.");
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        if (medicalHistory == null) medicalHistory = "";
        this.medicalHistory = medicalHistory.trim();
    }

    @Override
    public String getDetails() {
        return "Patient | ID=" + id + " | " + name + " | age=" + age + " | history=" + medicalHistory;
    }
}
