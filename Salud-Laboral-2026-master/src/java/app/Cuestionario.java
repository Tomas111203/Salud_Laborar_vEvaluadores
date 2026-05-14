package app;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.logging.Level;

public class Cuestionario extends HttpServlet {
    private static final Logger logger = Logger.getLogger(Cuestionario.class.getName());
    PrintWriter out;
    Cookie[] cookies;
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
       
        cookies = request.getCookies(); 
        if (cookies == null) {
            cookies = new Cookie[0];
        }
        response.setContentType("text/html;charset=UTF-8");
        out = response.getWriter();
        try {
            encabezadoHTML();
            ArrayList<Pregunta> preguntas = readDataFromDatabase();
            ArrayList<Secciones> secciones = readDataFromDatabase2();
            ArrayList<Total_secciones> total_secciones = readDataFromDatabase3();
            request.getSession().setAttribute("preguntas", preguntas);
            generarCuestionario(preguntas, secciones, total_secciones);  
        } catch (SQLException e) {
            out.println("<h1>Error al obtener datos de la base de datos</h1>");
            out.println("<p>Por favor, intente nuevamente más tarde.</p>");
            e.printStackTrace();
        } catch (ServletException e) {
            out.println("<h1>Error en el servidor</h1>");
            out.println("<p>" + e.getMessage() + "</p>");
            e.printStackTrace();
        }
    }
    
    public class Total_secciones {
        private int total_secciones;
        public int getTotal_secciones() {
            return total_secciones;
        }
        public void setTotal_secciones(int total_secciones) {
            this.total_secciones = total_secciones;
        }
    }
    
    public class Secciones {
        private String nombre_seccion;
        private int id_seccion;
        
        public int getId_seccion() {
            return id_seccion;
        }
        public void setId_seccion(int id_seccion) {
            this.id_seccion = id_seccion;
        }
        public String getNombre_seccion() {
            return nombre_seccion;
        }
        public void setNombre_seccion(String nombre_seccion) {
            this.nombre_seccion = nombre_seccion;
        }
    }
    
    public class Pregunta {
        private int id_pregunta;
        private String pregunta;
        private String respuesta;
        private String tipo;
        private int seccion;
        private String seccion_evaluacion;
        private String valor;

        public int getId_pregunta() {
            return id_pregunta;
        }
        public void setId_pregunta(int id_pregunta) {
            this.id_pregunta = id_pregunta;
        }
        public String getPregunta() {
            return pregunta;
        }
        public void setPregunta(String pregunta) {
            this.pregunta = pregunta;
        }
        public String getRespuesta() {
            return respuesta;
        }
        public void setRespuesta(String respuesta) {
            this.respuesta = respuesta;
        }
        public String getTipo() {
            return tipo;
        }
        public void setTipo(String tipo) {
            this.tipo = tipo;
        }
        public int getSeccion() {
            return seccion;
        }
        public void setSeccion(int seccion) {
            this.seccion = seccion;
        }
        public String getSeccion_evaluacion() {
            return seccion_evaluacion;
        }
        public void setSeccion_evaluacion(String seccion_evaluacion) {
            this.seccion_evaluacion = seccion_evaluacion;
        }
        public String getValor() {
            return valor;
        }
        public void setValor(String valor) {
            this.valor = valor;
        }
    }
    
    private ArrayList<Total_secciones> readDataFromDatabase3() throws SQLException, ServletException {
    ArrayList<Total_secciones> total_secciones = new ArrayList<>();
    
    try (Connection connection = DatabaseConnection.getConnection();
         CallableStatement statement = connection.prepareCall("{CALL sp_obtener_total_secciones()}");
         ResultSet resultSet = statement.executeQuery()) {
        
        if (resultSet.next()) {
            Total_secciones total = new Total_secciones();
            total.setTotal_secciones(resultSet.getInt("TOTAL_SECCION"));
            total_secciones.add(total);
        }
    }
    return total_secciones;
}
    
    private ArrayList<Secciones> readDataFromDatabase2() throws SQLException, ServletException {
        ArrayList<Secciones> secciones = new ArrayList<>();
        Connection connection = null;
        CallableStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            statement = connection.prepareCall("{CALL sp_obtener_todas_secciones()}");
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Secciones seccion = new Secciones();
                seccion.setId_seccion(resultSet.getInt("ID_SECCION"));
                seccion.setNombre_seccion(resultSet.getString("NOMBRE_SECCION"));
                secciones.add(seccion);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener todas las secciones", e);
            throw new ServletException("Error al obtener datos de secciones de la base de datos", e);
        } finally {
            // Cerrar recursos en orden inverso
            if (resultSet != null) {
                try { resultSet.close(); } catch (SQLException e) { logger.warning("Error al cerrar ResultSet: " + e.getMessage()); }
            }
            if (statement != null) {
                try { statement.close(); } catch (SQLException e) { logger.warning("Error al cerrar CallableStatement: " + e.getMessage()); }
            }
            if (connection != null) {
                try { connection.close(); } catch (SQLException e) { logger.warning("Error al cerrar Connection: " + e.getMessage()); }
            }
        }
        return secciones;
    }
    
    private ArrayList<Pregunta> readDataFromDatabase() throws SQLException, ServletException {
        ArrayList<Pregunta> preguntas = new ArrayList<>();
        Connection connection = null;
        CallableStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            statement = connection.prepareCall("{CALL sp_obtener_preguntas_respuestas()}");
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Pregunta pregunta = new Pregunta();
                pregunta.setId_pregunta(resultSet.getInt("ID_PREGUNTA"));
                pregunta.setPregunta(resultSet.getString("PREGUNTA"));
                pregunta.setTipo(resultSet.getString("TIPO"));
                pregunta.setSeccion(resultSet.getInt("SECCION"));

                String respuesta = resultSet.getString("RESPUESTA");
                pregunta.setRespuesta(respuesta != null ? respuesta : "");

                String valor = resultSet.getString("VALOR");
                pregunta.setValor(valor != null ? valor : "");

                String seccionEval = resultSet.getString("SECCION_EVALUACION");
                pregunta.setSeccion_evaluacion(seccionEval != null ? seccionEval : "");

                preguntas.add(pregunta);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener preguntas y respuestas", e);
            throw new ServletException("Error al obtener datos del cuestionario", e);
        } finally {
            // Cerrar recursos en orden inverso
            if (resultSet != null) {
                try { resultSet.close(); } catch (SQLException e) { logger.warning("Error al cerrar ResultSet: " + e.getMessage()); }
            }
            if (statement != null) {
                try { statement.close(); } catch (SQLException e) { logger.warning("Error al cerrar CallableStatement: " + e.getMessage()); }
            }
            if (connection != null) {
                try { connection.close(); } catch (SQLException e) { logger.warning("Error al cerrar Connection: " + e.getMessage()); }
            }
        }
        return preguntas;
    }

    private void generarCuestionario(ArrayList<Pregunta> preguntas, ArrayList<Secciones> secciones, ArrayList<Total_secciones> total_secciones) throws IOException {
        // Primero agrupamos las preguntas por sección
        Map<Integer, List<Pregunta>> preguntasPorSeccion = new HashMap<>();

        // Inicializar el mapa con todas las secciones existentes
        for (Secciones s : secciones) {
            preguntasPorSeccion.put(s.getId_seccion(), new ArrayList<>());
        }

        // Agrupar preguntas por su sección
        for (Pregunta pregunta : preguntas) {
            if (pregunta != null) {
                int seccion = pregunta.getSeccion();
                preguntasPorSeccion.computeIfAbsent(seccion, k -> new ArrayList<>()).add(pregunta);
            }
        }

        out.println("<div class='container-fluid'>");
        for(Total_secciones t: total_secciones) {
            out.println("<p id='total_seccion' hidden>"+t.getTotal_secciones()+"</p>");
        }

        out.println("<form action='ProcesarCuestionario' method='post' class='needs-validation' novalidate>");
        out.println("<script src='Cuestionario.js'></script>");

        // Generar las secciones en orden
        for (Secciones sec : secciones) {
            int idSeccion = sec.getId_seccion();
            String nombreSeccion = sec.getNombre_seccion();
            List<Pregunta> preguntasSeccion = preguntasPorSeccion.get(idSeccion);

            if (preguntasSeccion == null || preguntasSeccion.isEmpty()) {
                continue; // Saltar secciones sin preguntas
            }

            // Mostrar la sección (la primera visible, las demás ocultas)
            if (idSeccion == 1) {
                out.println("<div id='"+idSeccion+"' class='seccion-activa'>");
            } else {
                out.println("<div id='"+idSeccion+"' class='seccion-oculta' hidden>");
            }
            out.println("<h2 class='py-3 mb-4 rounded text-center' style='background-color: #092660; color: white;'>"+nombreSeccion+"</h2>");

            // Generar todas las preguntas de esta sección
            for (Pregunta pregunta : preguntasSeccion) {
                generarPreguntaHTML(pregunta);
            }

            out.println("</div>"); // Cierre de la sección
        }

        out.println("</div>"); // Cierre del container-fluid

        // Botón de enviar
        out.println("<div name='Boton_Env_Resultado' class='d-grid gap-2 d-md-flex justify-content-md-start mt-4'>");
        out.println("<input type='submit' value='Enviar respuestas' class='btn btn-primary btn-lg px-4'>");
        out.println("</div>");
        out.println("</form>");

        pieHTML();
    }

    // Método auxiliar para generar el HTML de una pregunta individual
    private void generarPreguntaHTML(Pregunta pregunta) throws IOException {
        ArrayList<String> opciones = new ArrayList<>();
        ArrayList<String> valores = new ArrayList<>();
        int id_pregunta = pregunta.getId_pregunta();
        String preguntaTexto = pregunta.getPregunta();
        String respuestas = pregunta.getRespuesta();
        String tipo = pregunta.getTipo();
        String seccion_evaluacion = pregunta.getSeccion_evaluacion();
        String valor = pregunta.getValor();
        String[] split = respuestas.split("_");
        String[] split2 = valor.split("_");

        // Contenedor de pregunta con atributos para la lógica de bifurcación
        out.println("<div class='mb-4 p-3 border rounded' data-pregunta-id='"+id_pregunta+"' data-seccion-evaluacion='"+seccion_evaluacion+"'>");

        switch(tipo) {
            case "text":
                if (id_pregunta == 84 || id_pregunta == 192 || id_pregunta == 193) {
                    // Campos especiales para presión arterial (sin cambios)
                    out.println("<div class='mb-4'>");
                    out.println("<label class='form-label fw-bold fs-5 text-start d-block' style='color: #092660;'>"+preguntaTexto+"</label>");
                    out.println("<div class='row g-3'>");
                    out.println("<div class='col-md-6'>");
                    out.println("<label for='P_"+id_pregunta+"_sist' class='form-label'>Sistólica</label>");
                    out.println("<input type='text' class='form-control' id='P_"+id_pregunta+"_sist' name='"+id_pregunta+"_sist' required pattern='\\d+' placeholder='Ej. 120' maxlength='3'>");
                    out.println("<div class='invalid-feedback'>Ingrese un valor numérico</div>");
                    out.println("</div>");
                    out.println("<div class='col-md-6'>");
                    out.println("<label for='P_"+id_pregunta+"_diast' class='form-label'>Diastólica</label>");
                    out.println("<input type='text' class='form-control' id='P_"+id_pregunta+"_diast' name='"+id_pregunta+"_diast' required pattern='\\d+' placeholder='Ej. 80' maxlength='3'>");
                    out.println("<div class='invalid-feedback'>Ingrese un valor numérico</div>");
                    out.println("</div>");
                    out.println("</div>");
                    out.println("</div>");
                } else {
                    // Campo de texto normal para otras preguntas - AGREGAR MAXLENGTH
                    out.println("<div class='mb-4'>");
                    out.println("<label for='P_"+id_pregunta+"' class='form-label fw-bold fs-5 text-start d-block' style='color: #092660;'>"+preguntaTexto+"</label>");
                    out.println("<input type='text' class='form-control w-100' id='P_"+id_pregunta+"' name='"+id_pregunta+"' required style='max-width: 100%;' maxlength='400'>");
                    out.println("</div>");
                }
            break;
    
            case "checkbox":
                out.println("<div class='fw-bold fs-5 mb-2 text-start' style='color: #092660;'>"+preguntaTexto+"</div>");
                for(int i = 0; i < split.length; i++) {
                    opciones.add(split[i]);
                    valores.add(split2[i]);
                    out.println("<div class='form-check text-start'>");
                    out.println("<input class='form-check-input' type='checkbox' id='P_"+id_pregunta+opciones.get(i)+"' name='P_"+id_pregunta+"' value='"+opciones.get(i)+"' " +
                               "onchange='manejarCambioRespuesta(this, "+id_pregunta+")'>");
                    out.println("<label class='form-check-label ms-2' for='P_"+id_pregunta+opciones.get(i)+"'>"+opciones.get(i)+"</label>");
                    out.println("</div>");
                }
                break;

            case "number":
                out.println("<div class='mb-4'>");
                out.println("<label for='P_"+id_pregunta+"' class='form-label fw-bold fs-5 d-block text-start' style='color: #092660;'>"+preguntaTexto+"</label>");

                // Caso especial para la pregunta 31
                if (id_pregunta == 31) {
                    out.println("<div class='row g-3 align-items-center'>");
                    out.println("<div class='col-md-6'>");
                    out.println("<input type='number' class='form-control' id='P_"+id_pregunta+"' name='"+id_pregunta+"' required style='width: 100%;'>");
                    out.println("</div>");
                    out.println("<div class='col-md-6'>");
                    out.println("<select class='form-select' id='P_"+id_pregunta+"_unidad' name='P_"+id_pregunta+"_unidad' required>");
                    out.println("<option value='' selected disabled>Seleccione unidad</option>");
                    out.println("<option value='Semanas'>Semanas</option>");
                    out.println("<option value='Meses'>Meses</option>");
                    out.println("<option value='Años'>Años</option>");
                    out.println("</select>");
                    out.println("</div>");
                    out.println("</div>");
                } else {
                    // Para otras preguntas numéricas, mantener el comportamiento original
                    out.println("<input type='number' class='form-control' id='P_"+id_pregunta+"' name='"+id_pregunta+"' required style='width: 100%; max-width: 100%;'>");
                }

                out.println("<div class='invalid-feedback'>Por favor ingrese un número válido</div>");
                out.println("</div>");
                break;

            case "radio":
                out.println("<div class='fw-bold fs-5 mb-2 text-start' style='color: #092660;'>"+preguntaTexto+"</div>");
                for(int i = 0; i < split.length; i++) {
                    opciones.add(split[i]);
                    valores.add(split2[i]);
                    out.println("<div class='form-check text-start'>");
                    out.println("<input class='form-check-input' type='radio' id='P_"+id_pregunta+"_"+i+"' name='P_"+id_pregunta+"' value='"+valores.get(i)+"' required " +
                               (id_pregunta == 4 ? "onchange='manejarOtroInput(this)'" : "") + ">");
                    out.println("<label class='form-check-label ms-2' for='P_"+id_pregunta+"_"+i+"'>"+opciones.get(i)+"</label>");
                    out.println("</div>");
                }

                // Solo para P_4 (Sexo)
                if(id_pregunta == 4) {
                    out.println("<div id='otroContainer' style='display:none;' class='mt-3 ms-4'>");
                    out.println("<input type='text' class='form-control' id='otroInput' "+
                               "placeholder='Ej: No binario, Género fluido' style='max-width: 300px;'>");
                    out.println("</div>");
                }
                out.println("<div class='invalid-feedback'>Por favor seleccione una opción</div>");
                break;

            case "date":
                out.println("<div class='mb-4'>");
                out.println("<label for='P_"+id_pregunta+"' class='form-label fw-bold fs-5 text-start d-block' style='color: #092660;'>"+preguntaTexto+"</label>");
                out.println("<input type='text' class='form-control w-100 flatpickr' id='P_"+id_pregunta+"' name='"+id_pregunta+"' required style='max-width: 100%;' readonly>");
                out.println("<div class='invalid-feedback'>Por favor seleccione una fecha</div>");
                out.println("</div>");

                // Script para inicializar flatpickr con el formato YYYY-MM-DD
                out.println("<script>");
                out.println("document.addEventListener('DOMContentLoaded', function() {");
                out.println("    flatpickr('#P_"+id_pregunta+"', {");
                out.println("        dateFormat: 'Y-m-d',"); // Formato ISO 8601 (igual que input type='date')
                out.println("        locale: 'es',"); // Opcional: para español
                out.println("        allowInput: false,");
                out.println("        clickOpens: true,");
                out.println("        disableMobile: true,"); // Mejor experiencia en móviles
                out.println("        onChange: function(selectedDates, dateStr, instance) {");
                out.println("            // Validar el campo cuando se selecciona una fecha");
                out.println("            if (dateStr) {");
                out.println("                instance.input.classList.remove('is-invalid');");
                out.println("            }");
                out.println("        }");
                out.println("    });");
                out.println("});");
                out.println("</script>");
                break;

            case "select":
                out.println("<label for='P"+id_pregunta+"' class='form-label fw-bold fs-5 text-start d-block' style='color: #092660;'>"+preguntaTexto+"</label>");
                out.println("<select class='form-select' id='P"+id_pregunta+"' name='P_"+id_pregunta+"' required onchange='manejarCambioRespuesta(this, "+id_pregunta+")'>");
                out.println("<option value='' selected disabled>Seleccione una opción</option>");
                for(int i = 0; i < split.length; i++) {
                    out.println("<option value='"+split[i]+"'>"+split[i]+"</option>");
                }
                out.println("</select>");
                out.println("<div class='invalid-feedback'>Por favor seleccione una opción</div>");
                break;
        }

        out.println("</div>"); // Cierre del contenedor de pregunta
    }
   
    private void encabezadoHTML() throws IOException {
    out.println("<!DOCTYPE html>");
    out.println("<html lang='es'>");
    out.println("<head>");
    out.println("<meta charset=\"UTF-8\">");
    out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
    out.println("<title>Guía de Valoración del trabajador</title>");
    out.println("<!-- Bootstrap 5 CSS -->");
    out.println("<link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/npm/flatpickr/dist/flatpickr.min.css\">");
    out.println("<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css\" rel=\"stylesheet\">");
    out.println("<link rel=\"shortcut icon\" href=\"img/favicon.ico\">");
    out.println("<link type=\"text/css\" rel=\"stylesheet\" href=\"Cuestionario.css\">");
    out.println("</head>");  
    out.println("<body class=\"bg-light\">");
    out.println("<div class=\"container py-4\">");
    out.println("<div class=\"card shadow\">");
    out.println("<div class=\"card-body p-4\">");
    
    // ========== AGREGAR IMAGEN CENTRADA ==========
    out.println("<div class=\"text-center mb-4\">");
    out.println("    <img src=\"img/ccs-depto-enfermeria-color 3.png\" alt=\"Departamento de Enfermería\" class=\"img-fluid\" style=\"max-height: 100px;\">");
    out.println("</div>");
    // ============================================
}
    
        private void pieHTML() throws IOException {
        out.println("</div>"); // Cierre de card-body
        out.println("</div>"); // Cierre de card

        out.println("<div class='container mt-4'>");
        out.println("<div class='row justify-content-between align-items-center g-0'>");

        // Columna Anterior
        out.println("<div class='col-auto'>");
        out.println("<form>");
        out.println("<input type='button' id='Anterior' hidden value='Anterior' onclick='PreguntaAnterior()' class='btn btn-secondary px-4 py-2'>");
        out.println("</form>");
        out.println("</div>");

        // Columna Menú (centro)
        out.println("<div class='col-auto'>");
        out.println("<a href=\"menu.jsp\" id=\"Menu\" class=\"btn btn-primary px-4 py-2\">Menú</a>");
        out.println("</div>");

        // Columna Siguiente
        out.println("<div class='col-auto'>");
        out.println("<form>");
        out.println("<input type='button' id='Siguiente' value='Siguiente' onclick='SiguientePregunta()' class='btn btn-primary px-4 py-2'>");
        out.println("</form>");
        out.println("</div>");

        out.println("</div>"); // Cierre row
        out.println("</div>"); // Cierre container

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

        // Scripts de Bootstrap
        out.println("<script src=\"https://cdn.jsdelivr.net/npm/flatpickr\"></script>");
        out.println("<script src=\"https://cdn.jsdelivr.net/npm/flatpickr/dist/l10n/es.js\"></script>");
        out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
        out.println("</body>");
        out.println("</html>");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    public String getServletInfo() {
        return "Cuestionario de evaluación laboral";
    }
}