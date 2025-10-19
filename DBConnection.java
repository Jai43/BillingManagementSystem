/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package billingmanagementsystemfx;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Jaijai
 */
public class DBConnection {
    
    static Connection con = null;

    public static Connection getConnection() {
        try {
            // Use the correct driver class for MySQL 8+
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Correct JDBC URL format
            String url = "jdbc:mysql://localhost:3306/DB_JavaFxBillingManagementSystem";
            String user = "root"; // change if needed
            String pass = "Francis_62";     // change if needed

            con = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return con;
    }

}
