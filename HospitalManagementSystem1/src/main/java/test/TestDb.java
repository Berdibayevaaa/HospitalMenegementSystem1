package test;
import database.DatabaseConnection;
import java.sql.Connection;

public class TestDb {
    public static void main(String[] args) {
        try (Connection c = DatabaseConnection.getConnection()) {
            System.out.println("CONNECTED: " + (c != null));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
