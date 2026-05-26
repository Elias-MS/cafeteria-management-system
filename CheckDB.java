
import java.sql.*;

public class CheckDB {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cafeteria", "root", "root");
            System.out.println("Connection successful to cafeteria db!");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
