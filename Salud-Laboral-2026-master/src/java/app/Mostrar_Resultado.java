package app;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.util.ArrayList;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Mostrar_Resultado extends HttpServlet {
    PrintWriter out;
    private static final Logger logger = Logger.getLogger(Mostrar_Resultado.class.getName());
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            ArrayList<Tabempleado> tabempleado = readDataFromDatabase();
            ArrayList<Tabresultado> tabresultado = readDataFromDatabase2();
            
            // Encabezado HTML con Bootstrap y estilos
            out.println("<!DOCTYPE html>");
            out.println("<html lang='es'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Resultados de Entrevistas</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css'>");
            out.println("<link rel=\"shortcut icon\" href=\"img/favicon.ico\">");
            out.println("<style>");
            out.println(":root {");
            out.println("  --uaa-blue: #092660;");
            out.println("  --uaa-gold: #FFD700;");
            out.println("  --uaa-light-blue: #e6f0ff;");
            out.println("  --uaa-dark-blue: #071d4d;");
            out.println("}");
            out.println(".card { border: 2px solid var(--uaa-blue); border-radius: 10px; }");
            out.println(".card-header { background-color: var(--uaa-blue); color: white; border-bottom: 3px solid var(--uaa-gold); }");
            out.println(".btn-uaa { background-color: var(--uaa-blue); color: white; }");
            out.println(".btn-uaa:hover { background-color: var(--uaa-dark-blue); color: white; }");
            out.println(".table-responsive { max-height: 500px; overflow-y: auto; }");
            out.println("@media (max-width: 768px) { .table-responsive { max-height: 300px; } }");
            out.println("body { background-color: var(--uaa-light-blue); min-height: 100vh; display: flex; flex-direction: column; align-items: stretch; }");
            out.println(".contact-footer { width: 100%; padding: 20px 15px; background-color: var(--uaa-light-blue); font-size: 0.9rem; color: var(--uaa-blue); margin-top: 2rem; text-align: center; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            
            // Contenedor principal
            out.println("<div class='container py-5'>");
            out.println("  <div class='row justify-content-center'>");
            out.println("    <div class='col-lg-10'>");
            out.println("      <div class='card shadow'>");
            out.println("        <div class='card-header text-center'>");
            out.println("          <h3 class='mb-0'><i class='bi bi-table me-2'></i>Resultados de Entrevistas</h3>");
            out.println("        </div>");
            out.println("        <div class='card-body'>");
            
            // Tabla de Empleados
            out.println("          <div class='mb-5'>");
            out.println("            <h4 class='text-center mb-4'><i class='bi bi-people-fill me-2'></i>Tabla de Empleados</h4>");
            out.println("            <div class='table-responsive'>");
            out.println("              <table id='tablaEmpleados' class='table table-striped table-hover table-bordered'>");
            out.println("                <thead class='table-dark'>");
            out.println("                  <tr>");
            out.println("                    <th>Folio</th>");
            out.println("                    <th>Nombre</th>");
            out.println("                    <th>Fecha de Nacimiento</th>");
            out.println("                    <th>Sexo</th>");
            out.println("                    <th>Estado Civil</th>");
            out.println("                    <th>Escolaridad</th>");
            out.println("                    <th>Empresa</th>");
            out.println("                    <th>Edad</th>");
            out.println("                    <th>Teléfono</th>");  // Nueva columna
            out.println("                    <th>Email</th>");    // Nueva columna
            out.println("                    <th>Advertencias</th>");
            out.println("                  </tr>");
            out.println("                </thead>");
            out.println("                <tbody>");
            
            for(Tabempleado empleado : tabempleado) {
                out.println("                  <tr style='cursor: pointer;'>");
                out.println("                    <td>" + empleado.getFolio() + "</td>");
                out.println("                    <td>" + empleado.getNombre() + "</td>");
                out.println("                    <td>" + empleado.getFechaNacimiento() + "</td>");
                out.println("                    <td>" + empleado.getSexo() + "</td>");
                out.println("                    <td>" + empleado.getEstadocivil() + "</td>");
                out.println("                    <td>" + empleado.getEscolaridad() + "</td>");
                out.println("                    <td>" + empleado.getEmpresa() + "</td>");
                out.println("                    <td>" + empleado.getEdad() + "</td>");
                out.println("                    <td>" + empleado.getTelefono()+"</td>"); // Teléfono
                out.println("                    <td>" + empleado.getEmail() + "</td>");     // Email
                out.println("                    <td>");
                out.println("                      <a href='VerAdvertencias?folio=" + empleado.getFolio() + "' class='btn btn-sm btn-dark'>Ver Detalles</a>");
                out.println("                    </td>");
                out.println("                  </tr>");
            }
            
            out.println("                </tbody>");
            out.println("              </table>");
            out.println("            </div>");
            out.println("          </div>");
            
            // Tabla de Resultados
            out.println("          <div class='mb-4'>");
            out.println("            <h4 class='text-center mb-4'><i class='bi bi-list-check me-2'></i>Tabla de Resultados</h4>");
            out.println("            <div class='table-responsive'>");
            out.println("              <table id='tablaResultados' class='table table-striped table-hover table-bordered'>");
            out.println("                <caption class='text-center fw-bold'>Seleccione un empleado para ver sus respuestas</caption>");
            out.println("                <thead class='table-dark'>");
            out.println("                  <tr>");
            out.println("                    <th>ID Pregunta</th>");
            out.println("                    <th>Folio</th>");
            out.println("                    <th>Respuesta</th>");
            out.println("                  </tr>");
            out.println("                </thead>");
            out.println("                <tbody>");
            
            for(Tabresultado resultado : tabresultado) {
                out.println("                  <tr>");
                out.println("                    <td>" + resultado.getId_pregunta() + "</td>");
                out.println("                    <td>" + resultado.getFolio() + "</td>");
                out.println("                    <td>" + resultado.getRespuesta() + "</td>");
                out.println("                  </tr>");
            }
            
            out.println("                </tbody>");
            out.println("              </table>");
            out.println("            </div>");
            out.println("          </div>");
            
            // Botones de acción
            out.println("          <div class='d-flex justify-content-between mt-4'>");
            out.println("            <a href='menu.jsp' class='btn btn-uaa'><i class='bi bi-arrow-left me-2'></i>Volver al Menú</a>");
            out.println("            <form action=\"\" method=\"post\">");
            out.println("              <button type=\"submit\" class=\"btn btn-success\">");
            out.println("            <i class=\"bi bi-file-excel me-2\"></i>Exportar a Excel</button>");
            out.println("          </form></div>");
            
            // Cierre de contenedores
            out.println("        </div>");
            out.println("      </div>");
            out.println("    </div>");
            out.println("  </div>");
            out.println("</div>");
            
            // Script para manejar la selección de empleados
            out.println("<script>");
            out.println("document.addEventListener('DOMContentLoaded', function() {");
            out.println("  // Manejar clic en filas de la tabla de empleados");
            out.println("  const filasEmpleados = document.querySelectorAll('#tablaEmpleados tbody tr');");
            out.println("  ");
            out.println("  filasEmpleados.forEach(fila => {");
            out.println("    fila.addEventListener('click', function() {");
            out.println("      // Remover clase activa de todas las filas");
            out.println("      filasEmpleados.forEach(f => f.classList.remove('table-active'));");
            out.println("      ");
            out.println("      // Agregar clase activa a la fila clickeada");
            out.println("      this.classList.add('table-active');");
            out.println("      ");
            out.println("      // Obtener el folio del empleado");
            out.println("      const folio = this.cells[0].textContent;");
            out.println("      ");
            out.println("      // Filtrar la tabla de resultados");
            out.println("      const filasResultados = document.querySelectorAll('#tablaResultados tbody tr');");
            out.println("      ");
            out.println("      filasResultados.forEach(filaResultado => {");
            out.println("        if (filaResultado.cells[1].textContent === folio) {");
            out.println("          filaResultado.style.display = '';");
            out.println("        } else {");
            out.println("          filaResultado.style.display = 'none';");
            out.println("        }");
            out.println("      });");
            out.println("      ");
            out.println("      // Actualizar el título de la tabla de resultados");
            out.println("      document.querySelector('#tablaResultados caption').textContent = ");
            out.println("        'Resultados para el empleado con folio: ' + folio;");
            out.println("    });");
            out.println("  });");
            out.println("});");
            out.println("</script>");
            
            // Scripts de Bootstrap
            out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
            // Footer de contacto técnico
            out.println("<footer class='contact-footer'>");
            out.println("  <div style='text-align: center;'>");
            out.println("    <div style='font-weight: bold; margin-bottom: 10px;'>Contacto Técnico</div>");
            out.println("    <div style='margin-bottom: 5px;'>Carlos Argelio Arévalo Mercado | carlos.arevalo@edu.uaa.mx | Ext. 51555</div>");
            out.println("    <div style='margin-bottom: 5px;'>Mariely Acosta Álvarez | mariely.acosta@edu.uaa.mx | Ext. 53155</div>");
            out.println("    <div style=\"margin-bottom: 15px;\">Lizeth Itziguery Solano Romo | lizeth.solano@edu.uaa.mx | Ext. 51551</div>");
            out.println("    <hr style='width: 60%; margin: 10px auto; border-top: 1px solid #092660;'>");
            out.println("    <div>© 2025</div>");
            out.println("    <div>Universidad Autónoma de Aguascalientes</div>");
            out.println("    <div>Todos los derechos reservados</div>");
            out.println("  </div>");
            out.println("</footer>");
            out.println("</body>");
            out.println("</html>");
            
        } catch (SQLException e) {
            out.println("<div class='alert alert-danger m-4'>Error al obtener datos: " + e.getMessage() + "</div>");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Obtener datos de las tablas
            ArrayList<Tabempleado> empleados = readDataFromDatabase();
            ArrayList<Tabresultado> resultados = readDataFromDatabase2();

            // Obtener el mapeo de ID de pregunta a texto de pregunta
            Map<Integer, String> textosPreguntas = obtenerTextoPreguntas();

            // Obtener todas las preguntas únicas ordenadas por ID
            ArrayList<Integer> idsPreguntas = obtenerPreguntasUnicas(resultados);

            // Configurar respuesta como archivo Excel (CSV)
            response.setContentType("text/csv");
            response.setContentType("text/csv; charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=resultados_entrevistas.csv");

            // Añadir BOM (Byte Order Mark) para mejor compatibilidad con Excel
            PrintWriter writer = response.getWriter();
            writer.write('\uFEFF');  // BOM para UTF-8

            // Escribir encabezados
            writer.print("Marca Temporal,Folio,Nombre,Fecha de Nacimiento,Sexo,Estado Civil,Escolaridad,Empresa,Edad,Telefono,Email,Advertencias Generadas");

            // Agregar encabezados de preguntas con el texto completo
            for (Integer idPreg : idsPreguntas) {
                String textoPregunta = textosPreguntas.getOrDefault(idPreg, "Pregunta " + idPreg);
                writer.print("," + escapeCSV(textoPregunta));
            }
            writer.println();

            // Escribir datos de cada empleado con sus respuestas
            for (Tabempleado empleado : empleados) {
                // Datos básicos del empleado
                writer.print(
                    empleado.getMarcaTemporal()+","+
                    empleado.getFolio() + "," +
                    escapeCSV(empleado.getNombre()) + "," +
                    empleado.getFechaNacimiento() + "," +
                    empleado.getSexo() + "," +
                    empleado.getEstadocivil() + "," +
                    empleado.getEscolaridad() + "," +
                    escapeCSV(empleado.getEmpresa()) + "," +
                    empleado.getEdad() + "," +
                    empleado.getTelefono()+","+
                    empleado.getEmail()+","+
                    escapeCSV(empleado.getAdvertencias_generadas())
                );

                // Buscar respuestas para este empleado
                for (Integer idPreg : idsPreguntas) {
                    String respuesta = encontrarRespuesta(empleado.getFolio(), idPreg, resultados);
                    writer.print("," + escapeCSV(respuesta));
                }

                writer.println();
            }

            writer.close();

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Error al generar el archivo. Detalle: " + e.getMessage());
        }
    }

    private ArrayList<Integer> obtenerPreguntasUnicas(ArrayList<Tabresultado> resultados) {
        ArrayList<Integer> preguntas = new ArrayList<>();

        for (Tabresultado res : resultados) {
            if (!preguntas.contains(res.getId_pregunta())) {
                preguntas.add(res.getId_pregunta());
            }
        }

        preguntas.sort(Integer::compareTo);
        return preguntas;
    }

    private String encontrarRespuesta(String folio, int idPregunta, ArrayList<Tabresultado> resultados) {
        for (Tabresultado res : resultados) {
            if (res.getFolio().equals(folio) && res.getId_pregunta() == idPregunta) {
                return res.getRespuesta();
            }
        }
        return "";
    }

    private String escapeCSV(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"")
                             .replace("\n", " ")
                             .replace("\r", " ");
        if (escaped.contains(",") || escaped.contains("\"")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private ArrayList<Tabresultado> readDataFromDatabase2() throws SQLException {
        ArrayList<Tabresultado> tabresultado = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             CallableStatement statement = connection.prepareCall("{CALL sp_obtener_resultados_desencriptados()}");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Tabresultado tabresultados = new Tabresultado();
                tabresultados.setId_pregunta(resultSet.getInt("ID_PREGUNTA"));
                tabresultados.setFolio(resultSet.getString("FOLIO"));
                tabresultados.setRespuesta(resultSet.getString("RESPUESTA")); // Ya desencriptada
                tabresultado.add(tabresultados);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener resultados desencriptados", e);
            throw e;
        }
        return tabresultado;
    }

    private ArrayList<Tabempleado> readDataFromDatabase() throws SQLException {
        ArrayList<Tabempleado> tabempleado = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             CallableStatement statement = connection.prepareCall("{CALL sp_obtener_empleados_desencriptados()}");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Tabempleado tabempleados = new Tabempleado();
                tabempleados.setFolio(resultSet.getString("FOLIO"));
                tabempleados.setNombre(resultSet.getString("NOMBRE")); // Ya desencriptado
                tabempleados.setFechaNacimiento(resultSet.getString("FECHA_NACIMIENTO"));
                tabempleados.setSexo(resultSet.getString("SEXO"));
                tabempleados.setEstadocivil(resultSet.getString("ESTADO_CIVIL"));
                tabempleados.setEscolaridad(resultSet.getString("ESCOLARIDAD"));
                tabempleados.setEmpresa(resultSet.getString("EMPRESA"));
                tabempleados.setEdad(resultSet.getInt("EDAD"));
                tabempleados.setTelefono(resultSet.getString("TELEFONO"));
                tabempleados.setEmail(resultSet.getString("EMAIL"));
                tabempleados.setAdvertencias_generadas(resultSet.getString("ADVERTENCIAS_GENERADAS"));
                tabempleados.setMarcaTemporal(resultSet.getString("MARCA_TEMPORAL"));
                tabempleado.add(tabempleados);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener empleados desencriptados", e);
            throw e;
        }
        return tabempleado;
    }

    public class Tabempleado {
        private String FOLIO;
        private String NOMBRE;
        private String FECHA_NACIMIENTO;
        private String SEXO;
        private String ESTADO_CIVIL;
        private String ESCOLARIDAD;
        private String EMPRESA;
        private int EDAD;
        private String TELEFONO;
        private String EMAIL;
        private String ADVERTENCIAS_GENERADAS;
        private String MARCA_TEMPORAL;
        
        public String getFolio() { return FOLIO; }
        public void setFolio(String FOLIO) { this.FOLIO = FOLIO; }
        public String getNombre() { return NOMBRE; }
        public void setNombre(String NOMBRE) { this.NOMBRE = NOMBRE; }
        public String getFechaNacimiento() { return FECHA_NACIMIENTO; }
        public void setFechaNacimiento(String FECHA_NACIMIENTO) { this.FECHA_NACIMIENTO = FECHA_NACIMIENTO; }
        public String getSexo() { return SEXO; }
        public void setSexo(String SEXO) { this.SEXO = SEXO; }
        public String getEstadocivil() { return ESTADO_CIVIL; }
        public void setEstadocivil(String ESTADO_CIVIL) { this.ESTADO_CIVIL = ESTADO_CIVIL; }
        public String getEscolaridad() { return ESCOLARIDAD; }
        public void setEscolaridad(String ESCOLARIDAD) { this.ESCOLARIDAD = ESCOLARIDAD; }
        public String getEmpresa() { return EMPRESA; }
        public void setEmpresa(String EMPRESA) { this.EMPRESA = EMPRESA; }
        public int getEdad() { return EDAD; }
        public void setEdad(int EDAD) { this.EDAD = EDAD; }
        public String getAdvertencias_generadas() { return ADVERTENCIAS_GENERADAS; }
        public void setAdvertencias_generadas(String ADVERTENCIAS_GENERADAS) { 
            this.ADVERTENCIAS_GENERADAS = ADVERTENCIAS_GENERADAS; 
        }
        public String getTelefono() { return TELEFONO; }
        public void setTelefono(String TELEFONO) { this.TELEFONO = TELEFONO; }
        public String getEmail() { return EMAIL; }
        public void setEmail(String EMAIL) { this.EMAIL = EMAIL; }
        public String getMarcaTemporal() { return MARCA_TEMPORAL; }
        public void setMarcaTemporal(String MARCA_TEMPORAL) { this.MARCA_TEMPORAL = MARCA_TEMPORAL; }
    }

    public class Tabresultado {
        private int ID_PREGUNTA; 
        private String FOLIO;
        private String RESPUESTA;
        
        
        public int getId_pregunta() { return ID_PREGUNTA; }
        public void setId_pregunta(int ID_PREGUNTA) { this.ID_PREGUNTA = ID_PREGUNTA; }
        public String getFolio() { return FOLIO; }
        public void setFolio(String FOLIO) { this.FOLIO = FOLIO; }
        public String getRespuesta() { return RESPUESTA; }
        public void setRespuesta(String RESPUESTA) { this.RESPUESTA = RESPUESTA; }
    }
    
    private Map<Integer, String> obtenerTextoPreguntas() throws SQLException {
        Map<Integer, String> preguntasMap = new HashMap<>();
        
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT ID_PREGUNTA, PREGUNTA FROM CUESTIONARIO");
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                preguntasMap.put(resultSet.getInt("ID_PREGUNTA"), 
                              resultSet.getString("PREGUNTA"));
            }
        }
        return preguntasMap;
    }
}