/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:mysql://[HOST]:3306/entrevistas";
   private static final String DB_USER = "[USUARIO]";
   private static final String DB_PASSWORD = "[CONTRASEÑA]";
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Registrar shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    AbandonedConnectionCleanupThread.checkedShutdown();
                } catch (Throwable t) {
                    System.err.println("Error al limpiar conexiones abandonadas: " + t);
                }
            }));
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver no encontrado");
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}