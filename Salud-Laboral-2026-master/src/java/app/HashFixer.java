/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class HashFixer {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Obtener todos los usuarios
            String selectSql = "SELECT id_usuario, password_hash FROM usuarios";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            ResultSet rs = selectStmt.executeQuery();
            
            // 2. Para cada usuario, regenerar el hash si no es válido
            while (rs.next()) {
                String currentHash = rs.getString("password_hash");
                if (currentHash == null || !currentHash.startsWith("$2a$")) {
                    // Simula una contraseña por defecto (deberías pedirla o usar otro método)
                    String newHash = BCrypt.hashpw("password123", BCrypt.gensalt());
                    
                    // 3. Actualizar el hash
                    String updateSql = "UPDATE usuarios SET password_hash = ? WHERE id_usuario = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setString(1, newHash);
                    updateStmt.setInt(2, rs.getInt("id_usuario"));
                    updateStmt.executeUpdate();
                    updateStmt.close();
                    
                    System.out.println("Actualizado hash para usuario ID: " + rs.getInt("id_usuario"));
                }
            }
            
            System.out.println("Proceso completado");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
