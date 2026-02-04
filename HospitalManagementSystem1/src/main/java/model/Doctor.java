package model;

public class Doctor extends MedicalStaff implements Displayable {
    private String specialization;

    public Doctor(int id, String name, int age, String address, String specialization) {
        super(id, name, age, address);
        setSpecialization(specialization);
    }

    @Override
    public void work() {
        System.out.println("Doctor " + name + " is working as " + specialization + ".");
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    public String getSpecialization() { return specialization; }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty())
            throw new IllegalArgumentException("Specialization cannot be empty");
        this.specialization = specialization.trim();
    }

    @Override
    public String getDetails() {
        return "Doctor | ID=" + id + " | " + name + " | age=" + age + " | spec=" + specialization;
    }
}
