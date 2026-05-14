package app;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;

public class ProcesarCuestionario extends HttpServlet {
    PrintWriter out;
    Cookie[] cookies;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        cookies = request.getCookies();
        if (cookies == null) {
            cookies = new Cookie[0];
        }
        
        response.setContentType("text/html;charset=UTF-8");
        out = response.getWriter();

        ArrayList<Cuestionario.Pregunta> preguntas = (ArrayList<Cuestionario.Pregunta>) request.getSession().getAttribute("preguntas");

        if (preguntas == null) {
            out.println("No se encontraron preguntas en la sesión.");
            return;
        }

        try {
            ArrayList<String> datosPersonales = procesarYGuardarRespuestas(request, preguntas);
            mostrarMensajeExito(datosPersonales);
        } catch (IllegalArgumentException e) {
            mostrarError("Datos inválidos", e.getMessage(), true);
        } catch (SQLException e) {
            String errorMsg = "Error SQL: " + e.getMessage() + 
                         " [Código: " + e.getErrorCode() + 
                         ", Estado: " + e.getSQLState() + "]";
            mostrarError("Error de base de datos", errorMsg, false);
        } catch (Exception e) {
            mostrarError("Error inesperado", e.getMessage(), false);
        }
    }

    private void mostrarError(String titulo, String mensaje, boolean mostrarReintento) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='es'>");
        out.println("<head>");
        out.println("<title>Error</title>");
        out.println("<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css\" rel=\"stylesheet\">");
        out.println("<link rel=\"shortcut icon\" href=\"img/favicon.ico\">");
        out.println("</head>");
        out.println("<body class=\"bg-light\">");
        out.println("<div class=\"container py-5\">");
        out.println("<div class=\"alert alert-danger\">");
        out.println("<h2>" + titulo + "</h2>");
        out.println("<p>" + mensaje + "</p>");

        if (mostrarReintento) {
            out.println("<a href='javascript:history.back()' class='btn btn-warning'>Corregir datos</a>");
        }

        out.println("<a href='menu.jsp' class='btn btn-primary'>Volver al menú</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private ArrayList<String> procesarYGuardarRespuestas(HttpServletRequest request, 
        ArrayList<Cuestionario.Pregunta> preguntas) throws SQLException {

        ArrayList<String> datosPersonales = new ArrayList<>();
        ArrayList<Cuestionario.Pregunta> respuestasNoPersonales = new ArrayList<>();

        // 1. Recolectar todos los datos primero
        for (Cuestionario.Pregunta pregunta : preguntas) {
            String respuesta = procesarRespuestaPorTipo(request, pregunta.getId_pregunta(), 
                pregunta.getTipo(), pregunta.getRespuesta().split("_"));

            if (pregunta.getSeccion() == 1) { // Datos personales
                datosPersonales.add(respuesta);
            } else {
                respuestasNoPersonales.add(pregunta);
            }
        }

        // 2. Guardar datos personales primero (esto crea el folio)
        if (!guardarDatosPersonales(datosPersonales)) {
            throw new SQLException("No se pudieron guardar los datos personales");
        }

        // 3. Obtener el folio recién creado
        String folio = datosPersonales.get(7); // Asumiendo que el folio está en la posición 7
        if (folio == null || folio.isEmpty()) {
            throw new SQLException("No se pudo obtener el folio generado");
        }

        // 4. Ahora guardar las respuestas con el folio válido
        for (Cuestionario.Pregunta pregunta : respuestasNoPersonales) {
            String respuesta = procesarRespuestaPorTipo(request, pregunta.getId_pregunta(), 
                pregunta.getTipo(), pregunta.getRespuesta().split("_"));
            guardarRespuesta(pregunta.getId_pregunta(), folio, respuesta);
        }

        return datosPersonales;
    }

   private String procesarRespuestaPorTipo(HttpServletRequest request, int id_pregunta, String tipo, String[] opciones) {
    if (id_pregunta == 89) {
        String respuesta = request.getParameter("P_" + id_pregunta);
        if (respuesta == null || respuesta.isEmpty()) {
            return "NC";
        }
        
        // Mapear valores numéricos a texto
        switch(respuesta) {
            case "0":  return "Normal";
            case "5":  return "Sobrepeso";
            case "10": return "Obeso";
            default:   return "NC"; // Para valores inesperados
        }
    }
    // 1. Campos especiales (presión arterial)
    if (id_pregunta == 84 || id_pregunta == 192 || id_pregunta == 193) {
        String sistolica = request.getParameter(id_pregunta + "_sist");
        String diastolica = request.getParameter(id_pregunta + "_diast");
        if (sistolica == null || diastolica == null || sistolica.isEmpty() || diastolica.isEmpty()) {
            return "NC";
        }
        return sistolica + "/" + diastolica;
    }
    
    // 2. Manejo especial para la pregunta 31 (convertir a años)
    if (id_pregunta == 31) {
        String cantidadStr = request.getParameter(String.valueOf(id_pregunta));
        String unidad = request.getParameter("P_" + id_pregunta + "_unidad");
        
        if (cantidadStr == null || cantidadStr.isEmpty() || unidad == null || unidad.isEmpty()) {
            return "NC";
        }
        
        try {
            double cantidad = Double.parseDouble(cantidadStr);
            double cantidadEnAnios;
            
            switch(unidad) {
                case "Semanas":
                    cantidadEnAnios = cantidad / 52.1429; // 1 año = 52.1429 semanas
                    break;
                case "Meses":
                    cantidadEnAnios = cantidad / 12; // 1 año = 12 meses
                    break;
                case "Años":
                    cantidadEnAnios = cantidad;
                    break;
                default:
                    return "NC";
            }
            
            // Redondear a 2 decimales
            cantidadEnAnios = Math.round(cantidadEnAnios * 100.0) / 100.0;
            return String.valueOf(cantidadEnAnios);
        } catch (NumberFormatException e) {
            return "NC";
        }
    }

    // 2. Manejo de campos con "Otro" (Sexo P_4)
    String respuesta = request.getParameter("P_" + id_pregunta);
    if(id_pregunta == 4) {
        String respuestaRadio = request.getParameter("P_4");
        
        // Verificar si es "Otro" y tiene valor en el campo oculto
        if("Otro".equals(respuestaRadio)) {
            String otroValor = request.getParameter("otroInputHidden");
            return (otroValor != null && !otroValor.trim().isEmpty()) ? otroValor : "Otro";
        }
        return respuestaRadio != null ? respuestaRadio : "NC";
    }

    // 3. Procesamiento normal para otros tipos
    switch (tipo) {
            case "radio":
                return procesarRespuestaRadio(request, id_pregunta);
            case "checkbox":
                return procesarRespuestaCheckbox(request, id_pregunta);
            case "select":
                String selectRespuesta = request.getParameter("P_" + id_pregunta);
                return selectRespuesta != null ? selectRespuesta : "NC";
            default:
                String defaultRespuesta = request.getParameter(String.valueOf(id_pregunta));
                return defaultRespuesta != null ? defaultRespuesta : "NC";
        }
}

    private String procesarRespuestaRadio(HttpServletRequest request, int id_pregunta) {
        String respuesta = request.getParameter("P_" + id_pregunta);
        return respuesta != null ? respuesta : "NC";
    }

    private String procesarRespuestaCheckbox(HttpServletRequest request, int id_pregunta) {
        String[] respuestas = request.getParameterValues("P_" + id_pregunta);
        if (respuestas == null || respuestas.length == 0) return "NC";

        StringBuilder sb = new StringBuilder();
        for (String r : respuestas) {
            if (sb.length() > 0) {
                sb.append("_");
            }
            sb.append(r);
        }
        return sb.toString();
    }

    private void mostrarMensajeExito(ArrayList<String> datosPersonales) {
        // Obtener el folio de la última encuesta completada
        String folio = "";
        if (datosPersonales != null && datosPersonales.size() > 6) {
            folio = datosPersonales.get(7);
        }

        out.println("<!DOCTYPE html>");
        out.println("<html lang='es'>");
        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>Encuesta Completada</title>");
        out.println("<!-- Bootstrap 5 CSS -->");
        out.println("<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css\" rel=\"stylesheet\">");
        out.println("<link rel=\"shortcut icon\" href=\"img/favicon.ico\">");
        out.println("<style>");
        out.println("body { background-color: #f8f9fa; }");
        out.println(".card { border-radius: 15px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
        out.println(".btn-primary { background-color: #092660; border-color: #092660; }");
        out.println(".btn-primary:hover { background-color: #0a3a8a; border-color: #0a3a8a; }");
        out.println(".btn-success { background-color: #28a745; border-color: #28a745; }");
        out.println(".btn-success:hover { background-color: #218838; border-color: #1e7e34; }");
        out.println(".success-icon { color: #28a745; font-size: 5rem; margin-bottom: 1rem; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body class=\"bg-light\">");

        // Agregar el modal de consentimiento directamente en esta página
        out.println("<!-- Modal de Consentimiento -->");
        out.println("<div class=\"modal fade\" id=\"consentimientoModal\" tabindex=\"-1\" aria-labelledby=\"consentimientoModalLabel\" aria-hidden=\"true\">");
        out.println("<div class=\"modal-dialog modal-lg\">");
        out.println("<div class=\"modal-content\">");
        out.println("<div class=\"modal-header bg-primary text-white\">");
        out.println("<h5 class=\"modal-title\" id=\"consentimientoModalLabel\">Declaración de Consentimiento Informado</h5>");
        out.println("<button type=\"button\" class=\"btn-close btn-close-white\" data-bs-dismiss=\"modal\" aria-label=\"Close\"></button>");
        out.println("</div>");
        out.println("<div class=\"modal-body\" style=\"max-height: 60vh; overflow-y: auto;\">");
        out.println("<div class=\"consentimiento-text\">");
        out.println("<p class=\"fw-bold\">Por medio de la presente, se le informa de manera clara, precisa y veraz que su participación en el presente proyecto académico, realizado por estudiantes de la Licenciatura en Enfermería de la Universidad Autónoma de Aguascalientes (UAA), es completamente libre y voluntaria.</p>");
        out.println("<p>Se le garantiza que la información que usted proporcione será tratada con estricta confidencialidad, y que se respetarán en todo momento su intimidad, integridad física y bienestar psicológico.</p>");
        out.println("<p>Al aceptar participar, usted manifiesta su consentimiento informado para colaborar de manera activa en el desarrollo de este procedimiento.</p>");
        out.println("</div>");
        out.println("<div class=\"form-check mt-4\">");
        out.println("<input class=\"form-check-input\" type=\"checkbox\" id=\"aceptoConsentimiento\">");
        out.println("<label class=\"form-check-label fw-bold\" for=\"aceptoConsentimiento\">");
        out.println("He leído y acepto los términos del consentimiento informado");
        out.println("</label>");
        out.println("</div>");
        out.println("</div>");
        out.println("<div class=\"modal-footer\">");
        out.println("<button type=\"button\" class=\"btn btn-secondary\" data-bs-dismiss=\"modal\">Cancelar</button>");
        out.println("<button type=\"button\" class=\"btn btn-primary\" id=\"btnContinuarCuestionario\" disabled>Continuar al Cuestionario</button>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class=\"container py-5\">");
        out.println("<div class=\"row justify-content-center\">");
        out.println("<div class=\"col-md-8 col-lg-6\">");
        out.println("<div class=\"card p-4\">");
        out.println("<div class=\"card-body text-center\">");

        out.println("<div class=\"success-icon\">");
        out.println("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"80\" height=\"80\" fill=\"currentColor\" class=\"bi bi-check-circle-fill\" viewBox=\"0 0 16 16\">");
        out.println("<path d=\"M16 8A8 8 0 1 1 0 8a8 8 0 0 1 16 0zm-3.97-3.03a.75.75 0 0 0-1.08.022L7.477 9.417 5.384 7.323a.75.75 0 0 0-1.06 1.06L6.97 11.03a.75.75 0 0 0 1.079-.02l3.992-4.99a.75.75 0 0 0-.01-1.05z\"/>");
        out.println("</svg>");
        out.println("</div>");

        out.println("<h2 class=\"mb-3\" style=\"color: #092660;\">¡Encuesta Completada con Éxito!</h2>");
        out.println("<p class=\"lead mb-4\">Gracias por completar el cuestionario. Tus respuestas han sido registradas correctamente.</p>");

        out.println("<div class=\"d-grid gap-3 d-md-flex justify-content-center\">");
        out.println("<a href='menu.jsp' class='btn btn-primary px-4 py-2'>Volver al Menú Principal</a>");

        // Botón para ver advertencias (solo si tenemos folio)
        if (!folio.isEmpty()) {
            out.println("<a href='VerAdvertencias?folio=" + folio + "' class='btn btn-success px-4 py-2'>Ver Resultados y Advertencias</a>");
        }

        // Cambiar el enlace por un botón que abre el modal
        out.println("<button type=\"button\" class=\"btn btn-outline-secondary px-4 py-2\" id=\"btnOtraEncuesta\">Realizar otra encuesta</button>");
        out.println("</div>");

        out.println("<div class=\"mt-4 pt-3 border-top\">");
        out.println("<p class=\"text-muted small\">Si necesitas modificar tus respuestas, contacta al administrador del sistema.</p>");
        out.println("</div>");

        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");

        // Script para manejar el modal
        out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
        out.println("<script>");
        out.println("document.addEventListener('DOMContentLoaded', function() {");
        out.println("  const btnOtraEncuesta = document.getElementById('btnOtraEncuesta');");
        out.println("  const aceptoCheckbox = document.getElementById('aceptoConsentimiento');");
        out.println("  const btnContinuar = document.getElementById('btnContinuarCuestionario');");
        out.println("  const consentimientoModal = new bootstrap.Modal(document.getElementById('consentimientoModal'));");
        out.println("  ");
        out.println("  // Abrir modal al hacer clic en 'Realizar otra encuesta'");
        out.println("  btnOtraEncuesta.addEventListener('click', function() {");
        out.println("    consentimientoModal.show();");
        out.println("  });");
        out.println("  ");
        out.println("  // Habilitar botón cuando se acepta el consentimiento");
        out.println("  aceptoCheckbox.addEventListener('change', function() {");
        out.println("    btnContinuar.disabled = !this.checked;");
        out.println("  });");
        out.println("  ");
        out.println("  // Redirigir al cuestionario cuando se confirma");
        out.println("  btnContinuar.addEventListener('click', function() {");
        out.println("    window.location.href = 'Cuestionario';");
        out.println("  });");
        out.println("});");
        out.println("</script>");

        out.println("</body>");
        out.println("<script>");
        out.println("// Limpiar datos del cuestionario en localStorage al llegar aquí");
        out.println("if (window.localStorage) {");
        out.println("  console.log('Limpiando localStorage desde el servlet...');");
        out.println("  localStorage.removeItem('cuestionarioData');");
        out.println("}");
        out.println("</script>");
        out.println("</html>");
    }

    private boolean guardarDatosPersonales(ArrayList<String> datosPersonales) throws SQLException {
        if (datosPersonales.size() < 10) {
            throw new IllegalArgumentException("Faltan datos personales");
        }

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement stmt = conexion.prepareStatement(
                 "INSERT INTO EMPLEADO (NOMBRE, FECHA_NACIMIENTO, EDAD, SEXO, ESTADO_CIVIL, " +
                 "ESCOLARIDAD, EMPRESA, FOLIO, TELEFONO, EMAIL, MARCA_TEMPORAL) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())")) {

            // Solo 10 parámetros porque NOW() se ejecuta directamente en la base de datos
            stmt.setString(1, datosPersonales.get(0));
            stmt.setString(2, datosPersonales.get(1));
            stmt.setInt(3, Integer.parseInt(datosPersonales.get(2)));
            stmt.setString(4, datosPersonales.get(3));
            stmt.setString(5, datosPersonales.get(4));
            stmt.setString(6, datosPersonales.get(5));
            stmt.setString(7, datosPersonales.get(6));
            stmt.setString(8, datosPersonales.get(7)); // folio - NO se encripta
            stmt.setString(9, datosPersonales.get(8));
            stmt.setString(10, datosPersonales.get(9));
            // NOTA: No hay stmt.setXXX(11) porque NOW() se maneja internamente

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    private void guardarRespuesta(int id_pregunta, String folio, String respuesta) throws SQLException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement stmt = conexion.prepareStatement(
                "INSERT INTO RESULTADO (ID_PREGUNTA, FOLIO, RESPUESTA) VALUES (?, ?, ?)")) {

            stmt.setInt(1, id_pregunta);
            stmt.setString(2, folio);
            stmt.setString(3, respuesta);

            stmt.executeUpdate();
        } catch (SQLException e) {
            // Loggear el error con más detalles
            System.err.println("Error al guardar respuesta - Pregunta: " + id_pregunta + 
                             ", Folio: " + folio + ", Respuesta: " + respuesta);
            throw e; // Relanzar la excepción
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}