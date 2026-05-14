/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginServlet extends HttpServlet {
    
    private static final Logger logger = Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        logger.info("=== LOGIN ATTEMPT ===");
        logger.info("Username: " + username);
        
        // Debug de sesión existente
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            logger.info("Existing session ID: " + oldSession.getId());
            logger.info("Existing session user_id: " + oldSession.getAttribute("user_id"));
        } else {
            logger.info("No existing session");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Usar CallableStatement en lugar de PreparedStatement
            try (CallableStatement stmt = conn.prepareCall("{CALL sp_obtener_usuario_por_username(?)}")) {
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String storedHash = rs.getString("PASSWORD_HASH");

                    // Verifica que el hash sea válido antes de comparar
                    if (storedHash == null || !storedHash.startsWith("$2a$")) {
                        logger.warning("Invalid hash format for user: " + username);
                        request.setAttribute("error", "Error en las credenciales almacenadas");
                        request.getRequestDispatcher("index.jsp").forward(request, response);
                        return;
                    }

                    if (BCrypt.checkpw(password, storedHash)) {
                        // Invalidar sesión existente previa para evitar conflictos
                        if (oldSession != null) {
                            logger.info("Invalidating old session: " + oldSession.getId());
                            oldSession.invalidate();
                        }
                        
                        // Crear NUEVA sesión
                        HttpSession newSession = request.getSession(true);
                        newSession.setAttribute("user_id", rs.getInt("ID_USUARIO"));
                        newSession.setAttribute("username", rs.getString("USERNAME"));
                        newSession.setAttribute("role", rs.getString("ROL"));
                        
                        // Configurar timeout de sesión
                        newSession.setMaxInactiveInterval(30 * 60); // 30 minutos

                        logger.info("LOGIN SUCCESS - New session: " + newSession.getId());
                        logger.info("User ID set: " + newSession.getAttribute("user_id"));
                        logger.info("Username set: " + newSession.getAttribute("username"));
                        logger.info("Role set: " + newSession.getAttribute("role"));

                        // Manejar redirección
                        String redirectUrl = (String) newSession.getAttribute("redirectAfterLogin");
                        logger.info("Redirect URL from session: " + redirectUrl);
                        
                        if (redirectUrl != null && !redirectUrl.isEmpty() && 
                            !redirectUrl.contains("index.jsp") && !redirectUrl.contains("LoginServlet")) {
                            newSession.removeAttribute("redirectAfterLogin");
                            logger.info("Redirecting to saved URL: " + redirectUrl);
                            response.sendRedirect(redirectUrl);
                        } else {
                            logger.info("Redirecting to default: menu.jsp");
                            response.sendRedirect("menu.jsp");
                        }
                        return;
                    } else {
                        logger.warning("Password mismatch for user: " + username);
                    }
                   
                } else {
                    logger.warning("User not found or inactive: " + username);
                }

                request.setAttribute("error", "Usuario o contraseña incorrectos");
                request.getRequestDispatcher("index.jsp").forward(request, response);
            }
        } catch (SQLException e) {
    logger.log(Level.SEVERE, "Database error during login", e);
    
    // ✅ SOLO CAMBIA ESTAS LÍNEAS - Mostrar error completo en frontend
    String errorMessage = "Error de conexión con la base de datos: " + 
                         e.getMessage() + " - " + 
                         e.getSQLState() + " - " + 
                         e.getErrorCode();
    request.setAttribute("error", errorMessage);
    
    request.getRequestDispatcher("index.jsp").forward(request, response);
}
    }
}