
import java.sql.*;

public class ListStudents {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cafeteria", "root", "root");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id_card, full_name, app_password FROM cached_students LIMIT 5");
            while (rs.next()) {
                System.out.println("ID: " + rs.getString("id_card") + ", Name: " + rs.getString("full_name") + ", Pass: " + rs.getString("app_password"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
