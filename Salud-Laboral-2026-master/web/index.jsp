<%-- 
    Document   : index
    Created on : 20 abr 2025, 11:06:20 a.m.
    Author     : tomas
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inicio de Sesión - UAA</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="shortcut icon" href="img/favicon.ico">
    <link type="text/css" rel="stylesheet" href="Inicio_Sesion.css">
</head>
<body class="bg-light-blue">
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-lg-6 col-md-8">
                <div class="card shadow border-uaa login-container">
                    <div class="card-header uaa-header text-center py-3">
                        <h2 class="mb-0">INICIO DE SESIÓN</h2>
                    </div>
                    <div class="card-body p-4">
                        <%-- Mostrar mensaje de error si existe --%>
                        <% if (request.getAttribute("error") != null) { %>
                            <div class="alert alert-danger">${error}</div>
                        <% } %>                        
                        <form id="loginForm" action="LoginServlet" method="POST">
                            <div class="mb-4">
                                <label for="username" class="form-label fw-bold">Nombre de usuario</label>
                                <input type="text" class="form-control form-control-lg" id="username" name="username" required>
                            </div>
                            <div class="mb-4">
                                <label for="password" class="form-label fw-bold">Contraseña</label>
                                <input type="password" class="form-control form-control-lg" id="password" name="password" required>
                            </div>
                            <div class="d-grid">
                                <button type="submit" class="btn btn-uaa-primary btn-lg py-3">Iniciar Sesión</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
<%@include file="Contacto_Tecnico.jsp"%>

    <!-- Bootstrap JS Bundle with Popper -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>