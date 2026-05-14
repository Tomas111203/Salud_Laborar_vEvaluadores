package app;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.sql.CallableStatement;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.json.JSONObject;
import org.json.JSONArray;

public class VerAdvertencias extends HttpServlet {
    private static final Logger logger = Logger.getLogger(Mostrar_Resultado.class.getName());
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
       
            String folio = request.getParameter("folio");

            String nombreEmpleado = obtenerNombreEmpleado(folio);
            String sexo = obtenerSexoEmpleado(folio);
            
            // Primero verificar si ya existen advertencias generadas
            Map<String, List<String>> advertencias = obtenerAdvertenciasGuardadas(folio);
            
            if (advertencias == null) {
                // Si no existen, generarlas y guardarlas
 
                advertencias = generarTodasLasAdvertencias(folio, sexo);

                guardarAdvertenciasEnBD(folio, advertencias);
            }

            mostrarPaginaAdvertencias(out, folio, nombreEmpleado, advertencias);
            
        } catch (SQLException e) {
            mostrarError(out, "Error de base de datos: " + e.getMessage());
        } finally {
            out.close();
        }
    }
    
    private String obtenerSexoEmpleado(String folio) throws SQLException {
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement stmt = conexion.prepareStatement(
                 "SELECT SEXO FROM EMPLEADO WHERE FOLIO = ?")) {
            
            stmt.setString(1, folio);
            ResultSet rs = stmt.executeQuery();
            
            return rs.next() ? rs.getString("sexo") : "";
        }
    }
    
        private Map<String, List<String>> obtenerAdvertenciasGuardadas(String folio) throws SQLException {
         try (Connection conexion = DatabaseConnection.getConnection();
              CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_advertencias_por_folio(?)}")) {

             stmt.setString(1, folio);
             ResultSet rs = stmt.executeQuery();

             if (rs.next()) {
                 String advertenciasStr = rs.getString("ADVERTENCIAS_GENERADAS");
                 if (advertenciasStr != null && !advertenciasStr.isEmpty()) {
                     return parsearAdvertenciasGuardadas(advertenciasStr);
                 }
             }
             return null;
         } catch (SQLException e) {
             logger.log(Level.SEVERE, "Error al obtener advertencias para folio: " + folio, e);
             throw e;
         }
     }
    
    private Map<String, List<String>> parsearAdvertenciasGuardadas(String advertenciasStr) {
        Map<String, List<String>> advertencias = new HashMap<>();
        String[] categorias = advertenciasStr.split("\\|\\|\\|");
        
        for (String categoria : categorias) {
            if (categoria.trim().isEmpty()) continue;
            
            String[] partes = categoria.split(":::");
            if (partes.length == 2) {
                String nombreCategoria = partes[0];
                String[] items = partes[1].split(";;;");
                
                List<String> listaItems = new ArrayList<>();
                for (String item : items) {
                    if (!item.trim().isEmpty()) {
                        listaItems.add(item);
                    }
                }
                
                advertencias.put(nombreCategoria, listaItems);
            }
        }
        
        return advertencias.isEmpty() ? null : advertencias;
    }
    
    
    
    
public List<String> evaluarPerfilLipidico(String folio) {
    List<String> resultados = new ArrayList<>();
    
    try {
        // Obtener todos los valores lipídicos
        Map<String, String> valores = obtenerValoresLipidicos(folio);
        
        // Verificar si se realizó la prueba
        String pruebaLipidos = valores.getOrDefault("prueba_lipidos", "0");
        
        if (!"1".equalsIgnoreCase(pruebaLipidos)) {
            // Mostrar NA para todos los componentes si no se realizó la prueba
            resultados.add("Colesterol Total: NA");
            resultados.add("Colesterol HDL: NA");
            resultados.add("Colesterol LDL: NA");
            resultados.add("Triglicéridos: NA");
            resultados.add("Índice de riesgo cardiovascular: NA");
            return resultados;
        }
        
        // Evaluar cada componente solo si se realizó la prueba
        evaluarComponente(resultados, valores, "colesterol_total", "Colesterol Total");
        evaluarComponente(resultados, valores, "hdl", "Colesterol HDL");
        evaluarComponente(resultados, valores, "ldl", "Colesterol LDL");
        evaluarComponente(resultados, valores, "trigliceridos", "Triglicéridos");
        
        // Evaluación adicional de riesgo cardiovascular
        if (valores.containsKey("colesterol_total") && valores.containsKey("hdl")) {
            try {
                double colTotal = Double.parseDouble(valores.get("colesterol_total"));
                double hdl = Double.parseDouble(valores.get("hdl"));
                resultados.add(evaluarRiesgoCardiovascular(colTotal, hdl));
            } catch (NumberFormatException e) {
                resultados.add("No se pudo calcular el índice de riesgo cardiovascular");
            }
        }
        
    } catch (SQLException e) {
        resultados.add("Error al acceder a los datos del perfil lipídico");
        e.printStackTrace();
    }
    
    return resultados;
}

/**
 * Método genérico para evaluar cada componente lipídico
 */
private void evaluarComponente(List<String> resultados, Map<String, String> valores, 
                             String clave, String nombre) {
    String valorStr = valores.get(clave);
    if (valorStr != null && !valorStr.trim().isEmpty()) {
        try {
            double valor = Double.parseDouble(valorStr);
            String clasificacion;
            
            switch(nombre) {
                case "Colesterol Total":
                    clasificacion = clasificarColesterolTotal(valor);
                    break;
                case "Colesterol HDL":
                    clasificacion = clasificarHDL(valor);
                    break;
                case "Colesterol LDL":
                    clasificacion = clasificarLDL(valor);
                    break;
                case "Triglicéridos":
                    clasificacion = clasificarTrigliceridos(valor);
                    break;
                default:
                    clasificacion = "No clasificado";
            }
            
            resultados.add(String.format("%s: %.1f mg/dL (%s)", nombre, valor, clasificacion));
        } catch (NumberFormatException e) {
            resultados.add(String.format("Valor inválido para %s: %s", nombre, valorStr));
        }
    }
}

/**
 * Obtiene todos los valores lipídicos en una sola consulta
 */
private Map<String, String> obtenerValoresLipidicos(String folio) throws SQLException {
    Map<String, String> valores = new HashMap<>();
    
    String sql = "SELECT r.ID_PREGUNTA, res.RESPUESTA " +
                 "FROM RESPUESTA r " +
                 "JOIN RESULTADO res ON r.ID_PREGUNTA = res.ID_PREGUNTA " +
                 "WHERE res.FOLIO = ? AND r.ID_PREGUNTA IN (202, 203, 204, 205, 206)";
    
    try (Connection conexion = DatabaseConnection.getConnection();
         PreparedStatement stmt = conexion.prepareStatement(sql)) {
        
        stmt.setString(1, folio);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            int idPregunta = rs.getInt("ID_PREGUNTA");
            String respuesta = rs.getString("RESPUESTA");
            
            switch(idPregunta) {
                case 202: valores.put("prueba_lipidos", respuesta); break;
                case 203: valores.put("colesterol_total", respuesta); break;
                case 204: valores.put("trigliceridos", respuesta); break;
                case 205: valores.put("ldl", respuesta); break;
                case 206: valores.put("hdl", respuesta); break;
            }
        }
    }
    
    return valores;
}

/**
 * Clasificación del colesterol total
 */
private String clasificarColesterolTotal(double valor) {
    if (valor < 200) return "Óptimo (<200 mg/dL)";
    if (valor <= 239) return "Límite alto (200-239 mg/dL)";
    return "Alto (≥240 mg/dL, riesgo cardiovascular aumentado)";
}

/**
 * Clasificación del HDL
 */
private String clasificarHDL(double valor) {
    if (valor < 40) return "Bajo (<40 mg/dL, riesgo aumentado)";
    if (valor < 60) return "Normal (40-59 mg/dL)";
    return "Alto (≥60 mg/dL, protector)";
}

/**
 * Clasificación del LDL
 */
private String clasificarLDL(double valor) {
    if (valor < 100) return "Ideal (<100 mg/dL)";
    if (valor <= 129) return "Casi óptimo (100-129 mg/dL)";
    if (valor <= 159) return "Límite alto (130-159 mg/dL)";
    if (valor <= 189) return "Alto (160-189 mg/dL)";
    return "Muy alto (≥190 mg/dL, riesgo cardiovascular significativo)";
}

/**
 * Clasificación de triglicéridos
 */
private String clasificarTrigliceridos(double valor) {
    if (valor < 150) return "Normal (<150 mg/dL)";
    if (valor <= 199) return "Límite alto (150-199 mg/dL)";
    if (valor <= 499) return "Alto (200-499 mg/dL)";
    return "Muy alto (≥500 mg/dL, riesgo de pancreatitis)";
}

/**
 * Evalúa el índice de riesgo cardiovascular (ratio colesterol total/HDL)
 */
private String evaluarRiesgoCardiovascular(double colTotal, double hdl) {
    if (hdl == 0) return "No se puede calcular riesgo (HDL=0)";
    
    double ratio = colTotal / hdl;
    String riesgo;
    
    if (ratio < 3.5) riesgo = "Riesgo bajo";
    else if (ratio <= 5.0) riesgo = "Riesgo moderado";
    else riesgo = "Riesgo alto";
    
    return String.format("Índice de riesgo cardiovascular (CT/HDL): %.1f (%s)", ratio, riesgo);
}

private String obtenerRespuesta(String folio, int idPregunta) throws SQLException {
    String respuesta = null;
    
    try (Connection conn = DatabaseConnection.getConnection();
         CallableStatement stmt = conn.prepareCall("{CALL sp_obtener_respuesta_desencriptada(?, ?)}")) {
        
        stmt.setString(1, folio);
        stmt.setInt(2, idPregunta);
        
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                respuesta = rs.getString("RESPUESTA"); // Ya desencriptada
            }
        }
    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Error al obtener respuesta desencriptada - Folio: " + folio + ", Pregunta: " + idPregunta, e);
        throw e;
    }
    
    return respuesta;
}

public List<String> evaluarGlucosa(String folio) throws SQLException {
    List<String> resultados = new ArrayList<>();
    
    // Obtener valores de la base de datos
    String glucosaStr = obtenerRespuesta(folio, 195); // Pregunta 195: Glucmeia (texto)
    String ayunasStr = obtenerRespuesta(folio, 196);  // Pregunta 196: ¿En ayunas? (radio 1=Si, 0=No)
    
    // Validar datos existentes
    if (glucosaStr == null || glucosaStr.trim().isEmpty()) {
        resultados.add("Glucosa: No se registró valor");
        return resultados;
    }
    
    try {
        double glucosa = Double.parseDouble(glucosaStr.trim());
        boolean enAyunas = "1".equals(ayunasStr); // 1=Si (ayunas), 0=No
        
        // Evaluar según los rangos clínicos
        if (enAyunas) {
            if (glucosa < 100) {
                resultados.add("Glucosa: " + glucosa + " mg/dL (NORMAL en ayunas)");
            } else if (glucosa <= 125) {
                resultados.add("Glucosa: " + glucosa + " mg/dL (PREDIABETES en ayunas)");
            } else {
                resultados.add("Glucosa: " + glucosa + " mg/dL (DIABETES en ayunas)");
            }
        } else {
            if (glucosa < 140) {
                resultados.add("Glucosa: " + glucosa + " mg/dL (NORMAL sin ayuno)");
            } else if (glucosa <= 199) {
                resultados.add("Glucosa: " + glucosa + " mg/dL (ELEVADO sin ayuno)");
            } else {
                resultados.add("Glucosa: " + glucosa + " mg/dL (DIABETES sin ayuno)");
            }
        }
        
    } catch (NumberFormatException e) {
        resultados.add("Glucosa: Valor inválido (" + glucosaStr + ")");
    }
    
    return resultados;
}


    // Clase para manejar valores que dependen del contexto
    private static class ValorPregunta {
        private int valorDefault;
        private Map<String, Integer> valoresEspeciales;

        public ValorPregunta(int valorDefault) {
            this.valorDefault = valorDefault;
            this.valoresEspeciales = new HashMap<>();
        }

        public ValorPregunta agregarValorEspecial(String contexto, int valor) {
            this.valoresEspeciales.put(contexto, valor);
            return this;
        }

        public int obtenerValor(String contexto) {
            return valoresEspeciales.getOrDefault(contexto, valorDefault);
        }
    }

    // Mapa de valores por pregunta (ID 1-30 según imagen)
    private Map<Integer, ValorPregunta> valoresPreguntas = new HashMap<Integer, ValorPregunta>() {{
        // Pregunta 1 - Valor variable según contexto
        put(1, new ValorPregunta(1)
            .agregarValorEspecial("espalda", 3)
            .agregarValorEspecial("piernas", 3));

        // Resto de preguntas con valores fijos
        put(2, new ValorPregunta(2));
        put(3, new ValorPregunta(2));
        put(4, new ValorPregunta(2));
        put(5, new ValorPregunta(1));
        put(6, new ValorPregunta(1));
        put(7, new ValorPregunta(3));

        // Grupos b y c (valores fijos)
        put(8, new ValorPregunta(1));
        put(9, new ValorPregunta(2));
        put(10, new ValorPregunta(3));
        put(11, new ValorPregunta(4));
        put(12, new ValorPregunta(1));
        put(13, new ValorPregunta(2));
        put(14, new ValorPregunta(3));

        // Grupo d (valores fijos)
        put(15, new ValorPregunta(2));
        put(16, new ValorPregunta(2));
        put(17, new ValorPregunta(2));
        put(18, new ValorPregunta(2));
        put(19, new ValorPregunta(2));
        put(20, new ValorPregunta(2));
        put(21, new ValorPregunta(2));
        put(22, new ValorPregunta(2));
        put(23, new ValorPregunta(2));
        put(24, new ValorPregunta(2));
        put(25, new ValorPregunta(2));
        put(26, new ValorPregunta(2));
        put(27, new ValorPregunta(2));
        put(28, new ValorPregunta(2));
        put(29, new ValorPregunta(2));
        put(30, new ValorPregunta(2));
    }};

    // Mapeo de IDs de base de datos (98-127) a IDs de imagen (1-30)
    private int idImagenAPreguntaBD(int idImagen) {
        return 97 + idImagen; // 1->98, 2->99, ..., 30->127
    }
    
    private void guardarAdvertenciasEnBD(String folio, Map<String, List<String>> advertencias) throws SQLException {
        StringBuilder sb = new StringBuilder();
        
        for (Map.Entry<String, List<String>> entry : advertencias.entrySet()) {
            sb.append(entry.getKey()).append(":::");
            
            for (String item : entry.getValue()) {
                sb.append(item).append(";;;");
            }
            
            sb.append("|||");
        }
        
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement stmt = conexion.prepareStatement(
                 "UPDATE EMPLEADO SET ADVERTENCIAS_GENERADAS = ? WHERE FOLIO = ?")) {
            
            stmt.setString(1, sb.toString());
            stmt.setString(2, folio);
            stmt.executeUpdate();
        }
    }
    
    private String obtenerNombreEmpleado(String folio) throws SQLException {
        try (Connection conexion = DatabaseConnection.getConnection();
             CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_nombre_desencriptado(?)}")) {

            stmt.setString(1, folio);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("NOMBRE") : "Empleado no encontrado";
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener nombre desencriptado para folio: " + folio, e);
            return "Error al obtener nombre";
        }
    }
    
private Map<String, List<String>> generarTodasLasAdvertencias(String folio, String sexo) throws SQLException {
    Map<String, List<String>> advertencias = new HashMap<>();
    
    // Obtener todas las secciones de evaluación de la guía
    List<SeccionEvaluacion> secciones = obtenerSeccionesEvaluacion();

    // Procesar cada sección (la BD ya evalúa automáticamente las secciones 35-38 para lípidos)
    for (SeccionEvaluacion seccion : secciones) {
        // Saltar la sección especial (se manejará aparte)
        if (seccion.getSeccionEvaluacion() == 20) continue;
        
        // Caso especial para sección 39 (glucosa) - no evaluar aquí, se evalúa después
        if (seccion.getSeccionEvaluacion() == 39) continue;
        
        String resultado = evaluarSeccion(folio, sexo, seccion);
        if (resultado != null && !resultado.isEmpty()) {
            String categoria = determinarCategoria(seccion.getSeccionEvaluacion());
            advertencias.computeIfAbsent(categoria, k -> new ArrayList<>()).add(resultado);
        }
    }

    // Procesar sección especial (preguntas 98-127)
    List<String> resultadosEspeciales = evaluarSeccionEspecial(folio);
    if (!resultadosEspeciales.isEmpty()) {
        advertencias.put("Actividad Física", resultadosEspeciales);
    }
    
    // ⚠️ ELIMINADO: No llamar a evaluarPerfilLipidico() porque ya lo hace la BD
    
    // Evaluar glucosa y agregar al perfil lipídico (esto SÍ es necesario)
    try {
        List<String> resultadosGlucosa = evaluarGlucosa(folio);
        if (!resultadosGlucosa.isEmpty()) {
            // Si ya existe la categoría "Perfil Lipídico" (creada por la BD), agregar glucosa
            if (advertencias.containsKey("Perfil Lipídico")) {
                advertencias.get("Perfil Lipídico").addAll(resultadosGlucosa);
            } else {
                // Si no existe, crear la categoría sólo con glucosa
                advertencias.put("Perfil Lipídico", resultadosGlucosa);
            }
        }
    } catch (SQLException e) {
        // Manejar error sin detener el proceso
        List<String> errorGlucosa = new ArrayList<>();
        errorGlucosa.add("Error al evaluar glucosa: " + e.getMessage());
        
        if (advertencias.containsKey("Perfil Lipídico")) {
            advertencias.get("Perfil Lipídico").addAll(errorGlucosa);
        } else {
            advertencias.put("Perfil Lipídico", errorGlucosa);
        }
    }
    
    return advertencias;
}
    
    private List<SeccionEvaluacion> obtenerSeccionesEvaluacion() throws SQLException {
        List<SeccionEvaluacion> secciones = new ArrayList<>();
        
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement stmt = conexion.prepareStatement(
                 "SELECT * FROM GUIA_DE_EVALUACION ORDER BY SECCION_EVALUACION")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                SeccionEvaluacion seccion = new SeccionEvaluacion();
                seccion.setSeccionEvaluacion(rs.getDouble("SECCION_EVALUACION"));
                seccion.setTipoEvaluacion(rs.getString("TIPO_EVALUACION"));
                seccion.setPuntajeMaximo(rs.getInt("PUNTAJE_MAXIMO"));
                seccion.setAdvertenciaSeccion(rs.getString("ADVERTENCIA_SECCION"));
                seccion.setParametrosAdicionales(rs.getString("PARAMETROS_ADICIONALES"));
                secciones.add(seccion);
            }
        }
        
        return secciones;
    }
    
    private String determinarCategoria(double seccionEvaluacion) {
        // Mapeo de secciones a categorías
        if (seccionEvaluacion >= 1 && seccionEvaluacion < 2) return "Valoración del Trabajo";
        if (seccionEvaluacion >= 2 && seccionEvaluacion < 18) return "Diagnósticos Presuntivos";
        if (seccionEvaluacion == 18) return "Dependencia de Nicotina";
        if (seccionEvaluacion == 19) return "Riesgo de Diabetes";
        if (seccionEvaluacion == 21) return "Probabilidad de Daño/Dependencia";
        if (seccionEvaluacion >= 22 && seccionEvaluacion < 30) return "Riesgos Laborales";
        if (seccionEvaluacion >= 30 && seccionEvaluacion <= 32) return "Salud Mental";
        if (seccionEvaluacion >= 33 && seccionEvaluacion <= 34) return "Resultados Prostáticos";
        if (seccionEvaluacion >= 35 && seccionEvaluacion <= 39) return "Perfil Lipídico";
        return "Otras Evaluaciones";
    }
    
   private String evaluarSeccion(String folio, String sexo, SeccionEvaluacion seccion) throws SQLException {
    // Caso especial para sección 39 (glucosa) - no evaluar aquí
    if (seccion.getSeccionEvaluacion() == 39) {
        return null;
    }
    
    // Caso especial para sección 1 y sus subsecciones
    if (seccion.getSeccionEvaluacion() == 1 || seccion.getSeccionEvaluacion() == 1.2 || seccion.getSeccionEvaluacion() == 1.3) {
        return evaluarSeccionEspecial1(folio, sexo, seccion);
    }
    

    List<Respuesta> respuestas = obtenerRespuestasPorSeccion(folio, seccion.getSeccionEvaluacion());
    if (respuestas.isEmpty()) return null;

    int puntajeTotal = 0;
    for (Respuesta respuesta : respuestas) {
        puntajeTotal += parsearValorRespuesta(respuesta.getRespuesta(), respuesta.getIdPregunta(), sexo);
    }
    

    switch(seccion.getTipoEvaluacion()) {
        case "UMBRAL": return evaluarTipoUmbral(puntajeTotal, seccion);
        case "BINARIO": return evaluarTipoBinario(puntajeTotal, seccion);
        case "NIVEL": return evaluarTipoNivel(puntajeTotal, seccion);
        case "GENERO": return evaluarTipoGenero(puntajeTotal, sexo, seccion);
        default: return null;
    }
}
    
    private String evaluarSeccionEspecial1(String folio, String sexo, SeccionEvaluacion seccion) throws SQLException {
        // Obtener todas las respuestas de la sección 1 y subsecciones (desencriptadas)
        List<Respuesta> respuestas = new ArrayList<>();

        try (Connection conexion = DatabaseConnection.getConnection();
             CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_respuestas_seccion_especial1(?)}")) {

            stmt.setString(1, folio);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Respuesta respuesta = new Respuesta();
                respuesta.setIdPregunta(rs.getInt("ID_PREGUNTA"));
                respuesta.setSeccionEvaluacion(rs.getDouble("SECCION_EVALUACION"));
                respuesta.setRespuesta(rs.getString("RESPUESTA")); // Ya desencriptada
                respuestas.add(respuesta);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener respuestas desencriptadas para sección especial 1 - Folio: " + folio, e);
            throw e;
        }

        // Calcular puntajes
        int puntajeTotal = 0;
        int puntajeSubseccion = 0;

        for (Respuesta respuesta : respuestas) {
            int valor = parsearValorRespuesta(respuesta.getRespuesta(), respuesta.getIdPregunta(), sexo);
            puntajeTotal += valor; // Suma para sección 1 completa

            // Suma para la subsección específica que estamos evaluando
            if (respuesta.getSeccionEvaluacion() == seccion.getSeccionEvaluacion()) {
                puntajeSubseccion += valor;
            }
        }

        // Usar puntajeSubseccion para 1.2 y 1.3, puntajeTotal para 1
        int puntajeAEvaluar = seccion.getSeccionEvaluacion() == 1 ? puntajeTotal : puntajeSubseccion;

        switch(seccion.getTipoEvaluacion()) {
            case "UMBRAL": return evaluarTipoUmbral(puntajeAEvaluar, seccion);
            case "BINARIO": return evaluarTipoBinario(puntajeAEvaluar, seccion);
            case "NIVEL": return evaluarTipoNivel(puntajeAEvaluar, seccion);
            case "GENERO": return evaluarTipoGenero(puntajeAEvaluar, sexo, seccion);
            default: return null;
        }
    }
    
    private List<Respuesta> obtenerRespuestasPorSeccion(String folio, double seccionEvaluacion) throws SQLException {
        List<Respuesta> respuestas = new ArrayList<>();

        try (Connection conexion = DatabaseConnection.getConnection();
             CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_respuestas_seccion_desencriptadas(?, ?)}")) {

            stmt.setString(1, folio);
            stmt.setDouble(2, seccionEvaluacion);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Respuesta respuesta = new Respuesta();
                    respuesta.setIdPregunta(rs.getInt("ID_PREGUNTA"));
                    respuesta.setSeccionEvaluacion(rs.getDouble("SECCION_EVALUACION"));
                    respuesta.setRespuesta(rs.getString("RESPUESTA")); // Ya desencriptada
                    respuestas.add(respuesta);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener respuestas desencriptadas para sección: " + seccionEvaluacion + " - Folio: " + folio, e);
            throw e;
        }
        return respuestas;
    }
    
   private int parsearValorRespuesta(String respuesta, int idPregunta, String sexo) {
        if (respuesta == null || respuesta.trim().isEmpty() || respuesta.equalsIgnoreCase("NC") || respuesta.equalsIgnoreCase("NA")) {
            return 0;
        }
        
         // CASO ESPECIAL: Para pregunta 89 (IMC) cuando se evalúa la sección 19 (Diabetes)
        if (idPregunta == 89) {
            // Convertir el texto almacenado de vuelta al valor numérico
            switch(respuesta) {
                case "Normal": return 0;
                case "Sobrepeso": return 5;
                case "Obeso": return 10;
                default: return 0;
            }
        }
    
        // Caso especial SOLO para pregunta 90 
        if (idPregunta == 90) {
            try {
                int valor = Integer.parseInt(respuesta);
                if (sexo.equalsIgnoreCase("Mujer") && valor >= 80) {
                    return 1; // Cumple condición para mujeres
                } else if (sexo.equalsIgnoreCase("Hombre") && valor >= 90) {
                    return 1; // Cumple condición para hombres
                }
                return 0; // No cumple condiciones
            } catch (NumberFormatException e) {
                return 0; // Si no es número válido
            }
        }

        // Comportamiento ORIGINAL para otras preguntas numéricas
        if (respuesta.contains("_")) {
            return respuesta.split("_").length; // Para respuestas checkbox
        }

        try {
            // Para otras preguntas numéricas, devolver el valor numérico directamente
            return Integer.parseInt(respuesta);
        } catch (NumberFormatException e) {
            // Para respuestas booleanas/texto
            return respuesta.equalsIgnoreCase("Si") || 
                   respuesta.equals("1") || 
                   respuesta.equalsIgnoreCase("true") ? 1 : 0;
        }
    }
    
    private String evaluarTipoUmbral(int puntajeTotal, SeccionEvaluacion seccion) {
        JSONObject params = new JSONObject(seccion.getParametrosAdicionales());
        int umbral = params.getInt("umbral");
        JSONArray mensajes = params.getJSONArray("mensajes");
        
        if (puntajeTotal >= umbral) {
            return seccion.getAdvertenciaSeccion() + " (" + puntajeTotal + "/" + seccion.getPuntajeMaximo() + " - " + mensajes.getString(0) + ")";
        } else if (mensajes.length() > 1) {
            return seccion.getAdvertenciaSeccion() + " (" + puntajeTotal + "/" + seccion.getPuntajeMaximo() + " - " + mensajes.getString(1) + ")";
        }
        return null;
    }
    
    private String evaluarTipoBinario(int puntajeTotal, SeccionEvaluacion seccion) {
        JSONObject params = new JSONObject(seccion.getParametrosAdicionales());
        int valor = params.getInt("valor");
        JSONArray mensajes = params.getJSONArray("mensajes");
        
        if (puntajeTotal == valor) {
            return seccion.getAdvertenciaSeccion() + " (" + puntajeTotal + "/" + seccion.getPuntajeMaximo() + " - " + mensajes.getString(0) + ")";
        }
        return null;
    }
    
    private String evaluarTipoNivel(int puntajeTotal, SeccionEvaluacion seccion) {
        JSONObject params = new JSONObject(seccion.getParametrosAdicionales());
        
        if (params.has("mensaje_base")) {
            // Para niveles simples (estrés, ansiedad, depresión)
            return params.getString("mensaje_base") + " " + puntajeTotal + "/" + seccion.getPuntajeMaximo();
        } else if (params.has("rangos")) {
            // Para niveles con rangos (dependencia nicotina)
            JSONArray rangos = params.getJSONArray("rangos");
            for (int i = 0; i < rangos.length(); i++) {
                JSONArray rango = rangos.getJSONArray(i);
                if (puntajeTotal >= rango.getInt(0) && puntajeTotal <= rango.getInt(1)) {
                    return seccion.getAdvertenciaSeccion() + ": " + puntajeTotal + "/" + seccion.getPuntajeMaximo() + " - " + rango.getString(2);
                }
            }
        }
        return null;
    }
    
    private String evaluarTipoGenero(int puntajeTotal, String sexo, SeccionEvaluacion seccion) {
        JSONObject params = new JSONObject(seccion.getParametrosAdicionales());
        JSONArray rangos;
        
        if (sexo.equalsIgnoreCase("Hombre") && params.has("hombre")) {
            rangos = params.getJSONArray("hombre");
        } else if (sexo.equalsIgnoreCase("Mujer") && params.has("mujer")) {
            rangos = params.getJSONArray("mujer");
        } else {
            return null;
        }
        
        for (int i = 0; i < rangos.length(); i++) {
            JSONArray rango = rangos.getJSONArray(i);
            if (puntajeTotal >= rango.getInt(0) && puntajeTotal <= rango.getInt(1)) {
                return seccion.getAdvertenciaSeccion() + ": " + puntajeTotal + "/" + seccion.getPuntajeMaximo() + " - " + rango.getString(2);
            }
        }
        return null;
    }
    
    private List<String> evaluarSeccionEspecial(String folio) throws SQLException {
        List<String> resultados = new ArrayList<>();

        // Miembros superiores
        int valorMiembrosSuperiores = calcularMiembrosSuperiores(folio);
        String nivelMiembros = valorMiembrosSuperiores >= 10 ? "Alta" : "Baja";
        resultados.add("Actividad en miembros superiores: " + valorMiembrosSuperiores + " (" + nivelMiembros + ")");

        // Espalda y cintura
        int valorEspalda = calcularEspaldaCintura(folio);
        String nivelEspalda = valorEspalda >= 12 ? "Alta" : "Baja";
        resultados.add("Actividad en espalda y cintura: " + valorEspalda + " (" + nivelEspalda + ")");

        // Piernas
        int valorPiernas = calcularPiernas(folio);
        String nivelPiernas = valorPiernas >= 11 ? "Alta" : "Baja";
        resultados.add("Actividad en piernas: " + valorPiernas + " (" + nivelPiernas + ")");

        return resultados;
    }

    private int calcularMiembrosSuperiores(String folio) throws SQLException {
        // Grupo a: Tomar el valor más alto de preguntas 1, 2, 7
        int grupoA = Math.max(
            obtenerValorPonderado(folio, 1, "miembros"), 
            Math.max(
                obtenerValorPonderado(folio, 2, "miembros"), 
                obtenerValorPonderado(folio, 7, "miembros")
            )
        );

        // Grupo b: Tomar el valor más alto de preguntas 8-11
        int grupoB = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 8),
                obtenerValorPonderado(folio, 9)
            ),
            Math.max(
                obtenerValorPonderado(folio, 10),
                obtenerValorPonderado(folio, 11)
            )
        );

        // Grupo c: Tomar el valor más alto de preguntas 12-14
        int grupoC = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 12),
                obtenerValorPonderado(folio, 13)
            ),
            obtenerValorPonderado(folio, 14)
        );

        // Grupo d: Sumar valores de preguntas 17, 19-21
        int grupoD = obtenerValorPonderado(folio, 17) +
                     obtenerValorPonderado(folio, 19) +
                     obtenerValorPonderado(folio, 20) +
                     obtenerValorPonderado(folio, 21);

        return grupoA + grupoB + grupoC + grupoD;
    }

    private int calcularEspaldaCintura(String folio) throws SQLException {
        // Grupo a: Tomar el valor más alto de preguntas 1, 3, 6
        int grupoA = Math.max(
            obtenerValorPonderado(folio, 1, "espalda"), 
            Math.max(
                obtenerValorPonderado(folio, 3, "espalda"), 
                obtenerValorPonderado(folio, 6, "espalda")
            )
        );

        // Grupo b: Tomar el valor más alto de preguntas 8-11
        int grupoB = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 8),
                obtenerValorPonderado(folio, 9)
            ),
            Math.max(
                obtenerValorPonderado(folio, 10),
                obtenerValorPonderado(folio, 11)
            )
        );

        // Grupo c: Tomar el valor más alto de preguntas 12-14
        int grupoC = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 12),
                obtenerValorPonderado(folio, 13)
            ),
            obtenerValorPonderado(folio, 14)
        );

        // Grupo d: Sumar valores de preguntas 15, 16, 18, 24
        int grupoD = obtenerValorPonderado(folio, 15) +
                     obtenerValorPonderado(folio, 16) +
                     obtenerValorPonderado(folio, 18) +
                     obtenerValorPonderado(folio, 24);

        return grupoA + grupoB + grupoC + grupoD;
    }

    private int calcularPiernas(String folio) throws SQLException {
        // Grupo a: Tomar el valor más alto de preguntas 1, 4, 5
        int grupoA = Math.max(
            obtenerValorPonderado(folio, 1, "piernas"), 
            Math.max(
                obtenerValorPonderado(folio, 4, "piernas"), 
                obtenerValorPonderado(folio, 5, "piernas")
            )
        );

        // Grupo b: Tomar el valor más alto de preguntas 8-11
        int grupoB = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 8),
                obtenerValorPonderado(folio, 9)
            ),
            Math.max(
                obtenerValorPonderado(folio, 10),
                obtenerValorPonderado(folio, 11)
            )
        );

        // Grupo c: Tomar el valor más alto de preguntas 12-14
        int grupoC = Math.max(
            Math.max(
                obtenerValorPonderado(folio, 12),
                obtenerValorPonderado(folio, 13)
            ),
            obtenerValorPonderado(folio, 14)
        );

        // Grupo d: Sumar valores de preguntas 22, 23, 25, 26, 27, 29
        int grupoD = obtenerValorPonderado(folio, 22) +
                     obtenerValorPonderado(folio, 23) +
                     obtenerValorPonderado(folio, 25) +
                     obtenerValorPonderado(folio, 26) +
                     obtenerValorPonderado(folio, 27) +
                     obtenerValorPonderado(folio, 29);

        return grupoA + grupoB + grupoC + grupoD;
    }

    // Versión con contexto (para preguntas que varían según la parte del cuerpo)
    private int obtenerValorPonderado(String folio, int idImagen, String contexto) throws SQLException {
        int idPreguntaBD = idImagenAPreguntaBD(idImagen);
        int valorBase = obtenerValorRespuestaSimple(folio, idPreguntaBD);

        ValorPregunta valorPregunta = valoresPreguntas.get(idImagen);
        if (valorPregunta == null) {
            return 0; // Por si acaso no está definida la pregunta
        }

        // Si la respuesta fue "Sí" (1), devolvemos el valor ponderado, sino 0
        return valorBase == 1 ? valorPregunta.obtenerValor(contexto) : 0;
    }

    // Versión sin contexto (para preguntas con valor fijo)
    private int obtenerValorPonderado(String folio, int idImagen) throws SQLException {
        return obtenerValorPonderado(folio, idImagen, "default");
    }

    private int obtenerValorRespuestaSimple(String folio, int pregunta) throws SQLException {
        try (Connection conexion = DatabaseConnection.getConnection();
             CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_respuesta_simple_desencriptada(?, ?)}")) {

            stmt.setString(1, folio);
            stmt.setInt(2, pregunta);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String respuesta = rs.getString("RESPUESTA"); // Ya desencriptada
                    if (respuesta == null || respuesta.trim().isEmpty() || respuesta.equalsIgnoreCase("NC") || respuesta.equalsIgnoreCase("NA")) {
                        return 0;
                    }
                    return respuesta.equalsIgnoreCase("Si") || 
                           respuesta.equals("1") || 
                           respuesta.equalsIgnoreCase("true") ? 1 : 0;
                }
                return 0;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener respuesta desencriptada - Folio: " + folio + ", Pregunta: " + pregunta, e);
            throw e;
        }
    }
    
    
    private void mostrarPaginaAdvertencias(PrintWriter out, String folio, String nombre, Map<String, List<String>> advertencias) throws SQLException {
        // Obtener los signos vitales
        Map<String, String> signosVitales = obtenerSignosVitales(folio);

        out.println("<!DOCTYPE html>");
        out.println("<html lang='es'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Resultados de Evaluación - " + nombre + "</title>");
        out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'>");
        out.println("<link rel=\"shortcut icon\" href=\"img/favicon.ico\">");
        out.println("<style>");
        out.println(".card { border-radius: 10px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
        out.println(".card-header { background-color: #092660; color: white; }");
        out.println(".seccion { margin-bottom: 20px; }");
        out.println(".seccion-titulo { font-weight: bold; color: #092660; margin-top: 20px; border-bottom: 2px solid #092660; padding-bottom: 5px; }");
        out.println(".resultado-item { padding: 10px; margin-bottom: 5px; border-left: 4px solid #092660; background-color: #f8f9fa; }");
        out.println(".nivel-alto { color: #dc3545; font-weight: bold; }");
        out.println(".nivel-moderado { color: #ffc107; font-weight: bold; }");
        out.println(".nivel-bajo { color: #28a745; font-weight: bold; }");
        out.println(".signos-vitales { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 15px; margin-top: 15px; }");
        out.println(".signo-item { background-color: #e9ecef; padding: 10px; border-radius: 5px; }");
        out.println(".signo-label { font-weight: bold; color: #092660; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body class='bg-light'>");
        out.println("<div class='container py-4'>");
        out.println("<div class='card'>");
        out.println("<div class='card-header'>");
        out.println("<h3 class='mb-0'>Resultados de Evaluación de Salud Laboral</h3>");
        out.println("<h4 class='mb-0'>" + nombre + " (Folio: " + folio + ")</h4>");
        out.println("</div>");
        out.println("<div class='card-body'>");

        // Mostrar primero los signos vitales
        if (!signosVitales.isEmpty()) {
            out.println("<div class='seccion'>");
            out.println("<h5 class='seccion-titulo'>Signos Vitales</h5>");
            out.println("<div class='signos-vitales'>");

            // Mostrar cada signo vital en un formato ordenado
            mostrarSignoVital(out, "Saturación de oxigeno", signosVitales.get("Saturación de oxigeno"), "%");
            mostrarSignoVital(out, "Presión promedio", signosVitales.get("Presión promedio"), "mmHg");
            mostrarSignoVital(out, "Clasificación presion",signosVitales.get("Clasificación presion"),"");
            mostrarSignoVital(out, "Frecuencia Cardiaca", signosVitales.get("Frecuencia Cardiaca"), "lpm");
            mostrarSignoVital(out, "Frecuencia Respiratoria", signosVitales.get("Frecuencia Respiratoria"), "rpm");
            mostrarSignoVital(out, "Temperatura", signosVitales.get("Temperatura"), "°C");
            mostrarSignoVital(out, "Peso", signosVitales.get("Peso"), "kg");
            mostrarSignoVital(out, "Talla", signosVitales.get("Talla"), "m");
            mostrarSignoVital(out, "IMC", signosVitales.get("IMC"), "");
            mostrarSignoVital(out, "Clasificacion IMC", signosVitales.get("Clasificacion IMC"), "");

            out.println("</div>");
            out.println("</div>");
        }

        // Mostrar el resto de las advertencias
        for (Map.Entry<String, List<String>> entry : advertencias.entrySet()) {
            out.println("<div class='seccion'>");
            out.println("<h5 class='seccion-titulo'>" + entry.getKey() + "</h5>");
            out.println("<div class='resultados'>");

            for (String item : entry.getValue()) {
                String itemResaltado = item
                    .replace("(Alta)", "<span class='nivel-alto'>(Alta)</span>")
                    .replace("(Alto)", "<span class='nivel-alto'>(Alto)</span>")
                    .replace("(Moderada)", "<span class='nivel-moderado'>(Moderada)</span>")
                    .replace("(Moderado)", "<span class='nivel-moderado'>(Moderado)</span>")
                    .replace("(Baja)", "<span class='nivel-bajo'>(Baja)</span>")
                    .replace("(Bajo)", "<span class='nivel-bajo'>(Bajo)</span>");

                out.println("<div class='resultado-item'>" + itemResaltado + "</div>");
            }

            out.println("</div>");
            out.println("</div>");
        }

        out.println("<div class='mt-4'>");
        out.println("<a href='Mostrar_Resultado' class='btn btn-primary'>Volver a la lista</a>");
        out.println("</div>");

        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private void mostrarSignoVital(PrintWriter out, String nombre, String valor, String unidad) {
        if (valor != null && !valor.trim().isEmpty()) {
            out.println("<div class='signo-item'>");
            out.println("<div class='signo-label'>" + nombre + "</div>");
            out.println("<div>" + valor + (unidad.isEmpty() ? "" : " " + unidad) + "</div>");
            out.println("</div>");
        }
    }
    
    private Map<String, String> obtenerSignosVitales(String folio) throws SQLException {
        Map<String, String> signosVitales = new HashMap<>();

        // Definir los IDs de las preguntas y sus nombres correspondientes
        Map<Integer, String> preguntas = new HashMap<>();
        preguntas.put(199, "Saturación de oxigeno");
        preguntas.put(193, "Presión promedio");
        preguntas.put(194, "Clasificación presion");
        preguntas.put(197, "Frecuencia Cardiaca");
        preguntas.put(221, "Frecuencia Respiratoria");
        preguntas.put(222, "Temperatura");
        preguntas.put(81, "Peso");
        preguntas.put(82, "Talla");
        preguntas.put(83, "IMC");
        preguntas.put(89, "Clasificacion IMC");

        // Convertir IDs a string separado por comas
        String preguntasStr = preguntas.keySet().stream()
                                     .map(String::valueOf)
                                     .collect(Collectors.joining(","));

        try (Connection conexion = DatabaseConnection.getConnection();
             CallableStatement stmt = conexion.prepareCall("{CALL sp_obtener_signos_vitales_desencriptados(?, ?)}")) {

            stmt.setString(1, folio);
            stmt.setString(2, preguntasStr);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int idPregunta = rs.getInt("ID_PREGUNTA");
                    String respuesta = rs.getString("RESPUESTA"); // Ya desencriptada
                    if (respuesta != null && !respuesta.trim().isEmpty()) {
                        signosVitales.put(preguntas.get(idPregunta), respuesta);
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener signos vitales desencriptados - Folio: " + folio, e);
            throw e;
        }

        return signosVitales;
    }
    private void mostrarError(PrintWriter out, String mensaje) {
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Error</title></head>");
        out.println("<body>");
        out.println("<div class='alert alert-danger'>" + mensaje + "</div>");
        out.println("<a href='Mostrar_Resultado' class='btn btn-primary'>Volver</a>");
        out.println("</body>");
        out.println("</html>");
    }
    
    // Clases auxiliares para manejar los datos
    private static class SeccionEvaluacion {
        private double seccionEvaluacion;
        private String tipoEvaluacion;
        private int puntajeMaximo;
        private String advertenciaSeccion;
        private String parametrosAdicionales;
        
        // Getters y setters
        public double getSeccionEvaluacion() { return seccionEvaluacion; }
        public void setSeccionEvaluacion(double seccionEvaluacion) { this.seccionEvaluacion = seccionEvaluacion; }
        public String getTipoEvaluacion() { return tipoEvaluacion; }
        public void setTipoEvaluacion(String tipoEvaluacion) { this.tipoEvaluacion = tipoEvaluacion; }
        public int getPuntajeMaximo() { return puntajeMaximo; }
        public void setPuntajeMaximo(int puntajeMaximo) { this.puntajeMaximo = puntajeMaximo; }
        public String getAdvertenciaSeccion() { return advertenciaSeccion; }
        public void setAdvertenciaSeccion(String advertenciaSeccion) { this.advertenciaSeccion = advertenciaSeccion; }
        public String getParametrosAdicionales() { return parametrosAdicionales; }
        public void setParametrosAdicionales(String parametrosAdicionales) { this.parametrosAdicionales = parametrosAdicionales; }
    }
    
    private static class Respuesta {
        private int idPregunta;
        private String respuesta;
        private String valor;
        private double seccionEvaluacion;
        
        // Getters y setters
        public int getIdPregunta() { return idPregunta; }
        public void setIdPregunta(int idPregunta) { this.idPregunta = idPregunta; }
        public String getRespuesta() { return respuesta; }
        public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
        public String getValor() { return valor; }
        public void setValor(String valor) { this.valor = valor; }
        public double getSeccionEvaluacion() { return seccionEvaluacion; }
        public void setSeccionEvaluacion(double seccionEvaluacion) { this.seccionEvaluacion = seccionEvaluacion; }
    }
}