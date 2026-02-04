package model;

public class Appointment {
    private int appointmentId;
    private String patientName;
    private String doctorName;
    private String date; // формат типа "2026-02-10"

    public Appointment(int appointmentId, String patientName, String doctorName, String date) {
        setAppointmentId(appointmentId);
        setPatientName(patientName);
        setDoctorName(doctorName);
        setDate(date);
    }

    public int getAppointmentId() { return appointmentId; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public String getDate() { return date; }

    public void setAppointmentId(int appointmentId) {
        if (appointmentId <= 0) throw new IllegalArgumentException("Appointment ID must be positive");
        this.appointmentId = appointmentId;
    }

    public void setPatientName(String patientName) {
        if (patientName == null || patientName.trim().isEmpty())
            throw new IllegalArgumentException("Patient name cannot be empty");
        this.patientName = patientName.trim();
    }

    public void setDoctorName(String doctorName) {
        if (doctorName == null || doctorName.trim().isEmpty())
            throw new IllegalArgumentException("Doctor name cannot be empty");
        this.doctorName = doctorName.trim();
    }

    public void setDate(String date) {
        if (date == null || date.trim().isEmpty())
            throw new IllegalArgumentException("Date cannot be empty");
        this.date = date.trim();
    }

    public void reschedule(String newDate) {
        setDate(newDate);
    }

    public void cancel() {
        this.date = "Cancelled";
    }

    @Override
    public String toString() {
        return "Appointment{ID=" + appointmentId +
                ", Patient='" + patientName + '\'' +
                ", Doctor='" + doctorName + '\'' +
                ", Date='" + date + '\'' +
                '}';
    }
}
