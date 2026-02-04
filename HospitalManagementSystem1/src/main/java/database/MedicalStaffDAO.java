package database;

import model.Doctor;
import model.MedicalStaff;
import model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicalStaffDAO {

    // CREATE
    public int insertDoctor(Doctor d) {
        String sql = "INSERT INTO medical_staff(staff_type, name, age, address, specialization) " +
                "VALUES ('DOCTOR', ?, ?, ?, ?)";
        return insertCommon(sql, d.getName(), d.getAge(), d.getAddress(), d.getSpecialization());
    }

    public int insertPatient(Patient p) {
        String sql = "INSERT INTO medical_staff(staff_type, name, age, address, medical_history) " +
                "VALUES ('PATIENT', ?, ?, ?, ?)";
        return insertCommon(sql, p.getName(), p.getAge(), p.getAddress(), p.getMedicalHistory());
    }

    private int insertCommon(String sql, String name, int age, String address, String lastField) {
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return -1;

        try {
            PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            st.setString(1, name);
            st.setInt(2, age);
            st.setString(3, address);
            st.setString(4, lastField);

            int rows = st.executeUpdate();
            if (rows == 0) return -1;

            ResultSet keys = st.getGeneratedKeys();
            int id = -1;
            if (keys.next()) id = keys.getInt(1);

            keys.close();
            st.close();
            return id;
        } catch (SQLException e) {
            System.out.println("Insert failed: " + e.getMessage());
            return -1;
        } finally {
            DatabaseConnection.closeConnection(c);
        }
    }

    // READ
    public List<MedicalStaff> getAllStaff() {
        return selectMany("SELECT * FROM medical_staff ORDER BY staff_id");
    }

    public List<MedicalStaff> getDoctorsOnly() {
        return selectMany("SELECT * FROM medical_staff WHERE staff_type='DOCTOR' ORDER BY staff_id");
    }

    public List<MedicalStaff> getPatientsOnly() {
        return selectMany("SELECT * FROM medical_staff WHERE staff_type='PATIENT' ORDER BY staff_id");
    }

    public MedicalStaff getById(int id) {
        String sql = "SELECT * FROM medical_staff WHERE staff_id = ?";
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return null;

        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setInt(1, id);
            ResultSet rs = st.executeQuery();
            MedicalStaff s = null;
            if (rs.next()) s = mapRow(rs);
            rs.close();
            st.close();
            return s;
        } catch (SQLException e) {
            System.out.println("getById failed: " + e.getMessage());
            return null;
        } finally {
            DatabaseConnection.closeConnection(c);
        }
    }

    // UPDATE (boolean)
    public boolean updateDoctor(int id, Doctor d) {
        String sql = "UPDATE medical_staff SET name=?, age=?, address=?, specialization=? " +
                "WHERE staff_id=? AND staff_type='DOCTOR'";
        return updateCommon(sql, id, d.getName(), d.getAge(), d.getAddress(), d.getSpecialization());
    }

    public boolean updatePatient(int id, Patient p) {
        String sql = "UPDATE medical_staff SET name=?, age=?, address=?, medical_history=? " +
                "WHERE staff_id=? AND staff_type='PATIENT'";
        return updateCommon(sql, id, p.getName(), p.getAge(), p.getAddress(), p.getMedicalHistory());
    }

    private boolean updateCommon(String sql, int id, String name, int age, String address, String lastField) {
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return false;

        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setString(1, name);
            st.setInt(2, age);
            st.setString(3, address);
            st.setString(4, lastField);
            st.setInt(5, id);

            int rows = st.executeUpdate();
            st.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Update failed: " + e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(c);
        }
    }

    // DELETE (boolean)
    public boolean deleteStaff(int id) {
        String sql = "DELETE FROM medical_staff WHERE staff_id = ?";
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return false;

        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setInt(1, id);
            int rows = st.executeUpdate();
            st.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Delete failed: " + e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(c);
        }
    }

    // SEARCH by name (ILIKE + %)
    public List<MedicalStaff> searchByName(String part) {
        String sql = "SELECT * FROM medical_staff WHERE name ILIKE ? ORDER BY name";
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return new ArrayList<>();

        List<MedicalStaff> list = new ArrayList<>();
        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setString(1, "%" + part + "%");
            ResultSet rs = st.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("Search name failed: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(c);
        }
        return list;
    }

    // numeric search: age BETWEEN
    public List<MedicalStaff> searchByAgeRange(int minAge, int maxAge) {
        String sql = "SELECT * FROM medical_staff WHERE age BETWEEN ? AND ? ORDER BY age DESC";
        return selectManyWith2Ints(sql, minAge, maxAge);
    }

    // numeric search: age >=
    public List<MedicalStaff> searchByMinAge(int minAge) {
        String sql = "SELECT * FROM medical_staff WHERE age >= ? ORDER BY age DESC";
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return new ArrayList<>();

        List<MedicalStaff> list = new ArrayList<>();
        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setInt(1, minAge);
            ResultSet rs = st.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("Search min age failed: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(c);
        }
        return list;
    }

    // helpers
    private List<MedicalStaff> selectMany(String sql) {
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return new ArrayList<>();

        List<MedicalStaff> list = new ArrayList<>();
        try {
            PreparedStatement st = c.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("Select failed: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(c);
        }
        return list;
    }

    private List<MedicalStaff> selectManyWith2Ints(String sql, int a, int b) {
        Connection c = DatabaseConnection.getConnection();
        if (c == null) return new ArrayList<>();

        List<MedicalStaff> list = new ArrayList<>();
        try {
            PreparedStatement st = c.prepareStatement(sql);
            st.setInt(1, a);
            st.setInt(2, b);
            ResultSet rs = st.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("Select failed: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(c);
        }
        return list;
    }

    private MedicalStaff mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("staff_id");
        String type = rs.getString("staff_type");
        String name = rs.getString("name");
        int age = rs.getInt("age");
        String address = rs.getString("address");

        if ("DOCTOR".equals(type)) {
            String spec = rs.getString("specialization");
            return new Doctor(id, name, age, address, spec);
        } else {
            String hist = rs.getString("medical_history");
            return new Patient(id, name, age, address, hist);
        }
    }
}
