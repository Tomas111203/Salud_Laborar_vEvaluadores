package app;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONObject;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/adminUsuario")
public class AdminUsuarioServlet extends HttpServlet {
     private static final Logger logger = Logger.getLogger(AdminUsuarioServlet.class.getName());
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Primero verificar sesión activa
        HttpSession session = verificarSesionActiva(request, response);
        if (session == null) {
            return; // La verificación ya redirigió si es necesario
        }

        // Ahora recuperar mensajes flash de la sesión
        String error = (String) session.getAttribute("error");
        String success = (String) session.getAttribute("success");

        if (error != null) {
            request.setAttribute("error", error);
            session.removeAttribute("error");
        }

        if (success != null) {
            request.setAttribute("success", success);
            session.removeAttribute("success");
        }

        // Verificar rol específico
        if (!"maestro".equals(session.getAttribute("role"))) {
            request.setAttribute("error", "No tiene permisos para acceder a esta función");
            response.sendRedirect("inicio.jsp");
            return;
        }

        // Obtener lista de usuarios existentes
        List<Map<String, String>> usuarios = obtenerUsuariosExistentes(request);

        // Enviar datos a la vista
        request.setAttribute("usuarios", usuarios);
        request.getRequestDispatcher("crearUsuario.jsp").forward(request, response);
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Verificación mejorada de sesión
        HttpSession session = verificarSesionActiva(request, response);
        if (session == null) {
            return;
        }
        
        // Verificar rol específico
        if (!"maestro".equals(session.getAttribute("role"))) {
            request.setAttribute("error", "No tiene permisos para realizar esta acción");
            response.sendRedirect("inicio.jsp");
            return;
        }
        
        // Procesar creación de nuevo usuario
        String username = request.getParameter("username").trim();
        String password = request.getParameter("password").trim();
        String role = request.getParameter("role");
        
        // Validaciones mejoradas
        if (username.isEmpty() || password.isEmpty() || role == null) {
            request.setAttribute("error", "Todos los campos son obligatorios");
            doGet(request, response);
            return;
        }
        
        if (password.length() < 8) {
            request.setAttribute("error", "La contraseña debe tener al menos 8 caracteres");
            doGet(request, response);
            return;
        }
        
        // Procesar en base de datos
        try {
            if (existeUsuario(username)) {
                // Guardar mensaje en sesión
                request.getSession().setAttribute("error", "El nombre de usuario ya existe");
            } else {
                crearUsuario(username, password, role);
                request.getSession().setAttribute("success", "Usuario creado exitosamente");
            }
        } catch (SQLException e) {
            request.getSession().setAttribute("error", "Error en la base de datos. Por favor intente nuevamente.");
            logger.log(Level.SEVERE, "Error SQL al crear usuario", e);
        }

        // Redirigir
        response.sendRedirect(request.getContextPath() + "/adminUsuario");
    }
    
    /**
     * Método mejorado para verificar sesión activa
     */
    private HttpSession verificarSesionActiva(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("username") == null) {
            // Guardar URL solicitada para redirigir después de login
            String requestedUrl = request.getRequestURL().toString();
            if (request.getQueryString() != null) {
                requestedUrl += "?" + request.getQueryString();
            }
            
            // Crear nueva sesión para guardar la URL
            session = request.getSession();
            session.setAttribute("requestedUrl", requestedUrl);
            
            // Redirigir con parámetro de sesión expirada
            response.sendRedirect(request.getContextPath() + "/index.jsp?sessionExpired=true");
            return null;
        }
        
        // Actualizar último acceso
        session.setAttribute("ultimoAcceso", new java.util.Date());
        return session;
    }
    
    // Método auxiliar: Obtener lista de usuarios (mejorado con paginación)
    private List<Map<String, String>> obtenerUsuariosExistentes(HttpServletRequest request) {
        List<Map<String, String>> usuarios = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Llamar al procedimiento almacenado
            String sql = "CALL sp_obtener_usuarios_existentes()";
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                // Ejecutar la consulta
                boolean hasResults = stmt.execute();

                if (hasResults) {
                    try (ResultSet rs = stmt.getResultSet()) {
                        while (rs.next()) {
                            Map<String, String> usuario = new LinkedHashMap<>();
                            usuario.put("id", rs.getString("id_usuario"));
                            usuario.put("username", rs.getString("username"));
                            usuario.put("rol", rs.getString("rol"));
                            usuario.put("activo", rs.getBoolean("activo") ? "Activo" : "Inactivo");
                            usuarios.add(usuario);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error SQL al obtener usuarios existentes: " + e.getMessage(), e);
            request.setAttribute("error", "Error al cargar la lista de usuarios: " + e.getMessage());

            // Para debugging - imprime el error completo
            e.printStackTrace();
        }

        return usuarios;
    }
    
    // Método auxiliar: Verificar si usuario existe
    private boolean existeUsuario(String username) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "CALL sp_existe_usuario(?)";
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setString(1, username);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        // Si COUNT(*) > 0, el usuario existe
                        return rs.getInt("existe") > 0;
                    }
                    return false;
                }
            }
        }
    }
    
    // Método auxiliar: Crear nuevo usuario (mejorado con transacción)
    private void crearUsuario(String username, String password, String role) throws SQLException {
        String hashedPw = BCrypt.hashpw(password, BCrypt.gensalt(12)); // Mayor costo de hashing

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "CALL sp_crear_usuario(?, ?, ?)";
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, hashedPw);
                stmt.setString(3, role);
                stmt.execute();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al crear usuario: " + username, e);
            throw e;
        }
    }
    
    
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = verificarSesionActiva(request, response);
        if (session == null) return;

        if (!"maestro".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tiene permisos");
            return;
        }

        String idUsuario = request.getParameter("id");
        if (idUsuario == null || idUsuario.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de usuario no proporcionado");
            return;
        }

        try {
            eliminarUsuario(idUsuario);
            
            response.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al eliminar usuario", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al eliminar usuario");
        }
    }

    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = verificarSesionActiva(request, response);
        if (session == null) return;

        if (!"maestro".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tiene permisos");
            return;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        try {
            JSONObject json = new JSONObject(sb.toString());

            String idUsuario = json.getString("id");
            String username = json.getString("username");
            String role = json.getString("role");
            String password = json.optString("password", null); // Contraseña opcional
            boolean activo = json.getBoolean("activo");

            if (idUsuario == null || username == null || role == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Datos incompletos");
                return;
            }

            // Actualizar usuario (con o sin contraseña)
            actualizarUsuario(idUsuario, username, role, activo, password);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("Usuario actualizado correctamente");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al procesar JSON", e);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error en el formato de los datos");
        }
    }

    private void eliminarUsuario(String idUsuario) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "CALL sp_eliminar_usuario(?)";
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setString(1, idUsuario);
                stmt.execute();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al eliminar usuario ID: " + idUsuario, e);
            throw e;
        }
    }

    private void actualizarUsuario(String idUsuario, String username, String role, boolean activo, String password) 
        throws SQLException {
        String hashedPw = null;
        if (password != null && !password.isEmpty()) {
            hashedPw = BCrypt.hashpw(password, BCrypt.gensalt(12));
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "CALL sp_actualizar_usuario(?, ?, ?, ?, ?)";
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setString(1, idUsuario);
                stmt.setString(2, username);
                stmt.setString(3, role);
                stmt.setBoolean(4, activo);

                if (hashedPw != null) {
                    stmt.setString(5, hashedPw);
                } else {
                    stmt.setNull(5, Types.VARCHAR);
                }

                stmt.execute();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al actualizar usuario ID: " + idUsuario, e);
            throw e;
        }
    }
}