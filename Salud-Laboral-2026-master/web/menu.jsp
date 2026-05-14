<%-- 
    Document   : menu
    Created on : 21 abr 2025, 8:34:34 a.m.
    Author     : tilin
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Menú</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="shortcut icon" href="img/favicon.ico">
    <link rel="stylesheet" type="text/css" href="Menu_de_proyecto.css">
    <style>
        .border-uaa {
            border-color: #092660 !important;
        }
        .uaa-header {
            background-color: #092660;
            color: white;
        }
        .btn-uaa-primary {
            background-color: #092660;
            border-color: #092660;
            color: white;
        }
        .btn-uaa-primary:hover {
            background-color: #0a3a8a;
            border-color: #0a3a8a;
            color: white;
        }
        .copyright-footer {
            background-color: rgba(255, 255, 255, 0.8);
            border-radius: 5px 0 0 0;
        }
        .hover-container:hover {
            opacity: 0.95;
            transition: opacity 0.3s ease;
        }
        .menu-title {
            color: #092660;
            font-weight: bold;
        }
        .consentimiento-text {
            text-align: justify;
            line-height: 1.6;
        }
    </style>
</head>
<body class="bg-light">
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-lg-6 col-md-8 col-sm-10">
                <div class="card shadow border-uaa">
                    <!-- Encabezado con bienvenida personalizada -->
                   <div class="card-header uaa-header p-0 border-uaa position-relative overflow-hidden">
                        <!-- Contenedor padre para el efecto hover -->
                        <div class="hover-container w-100 h-100">
                            <div class="row g-0 h-100">
                                <!-- Sección izquierda (imagen) -->
                                <div class="col-md-4 d-flex align-items-center justify-content-center p-3">
                                    <img src="img/UAA-LOGO.png" alt="Logo" class="img-fluid" style="max-height: 80px;">
                                </div>

                                <!-- Sección derecha (texto) -->
                                <div class="col-md-8 d-flex align-items-center justify-content-center p-3 bg-white">
                                    <h1 class="text-center mb-0 menu-title w-100">
                                        MENÚ 
                                        <small class="d-block fs-4">Bienvenido, ${sessionScope.username}</small>
                                    </h1>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-4">
                        <div class="d-grid gap-3">
                            <!-- Opción común para ambos roles -->
                            <button type="button" class="btn btn-uaa-primary w-100 py-3" data-bs-toggle="modal" data-bs-target="#consentimientoModal">
                                Contestar Cuestionario
                            </button>
                            
                            <!-- Opción común para ambos roles -->
                            <form action="Mostrar_Resultado">
                                <input type="submit" value="Mostrar Resultado" class="btn btn-uaa-primary w-100 py-3">
                            </form>
                            
                            <!-- Opciones solo para profesores (maestros) -->
                            <c:if test="${sessionScope.role eq 'maestro'}">
                                <form action="AdminUsuarioServlet">
                                    <input type="submit" value="Gestionar Usuarios" class="btn btn-warning w-100 py-3">
                                </form>
                            </c:if>
                            
                            <!-- Botón de cierre de sesión -->
                            <button type="button" class="btn btn-danger w-100 py-3 mt-4" data-bs-toggle="modal" data-bs-target="#logoutModal">
                                Cerrar Sesión
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal de Consentimiento Informado -->
    <div class="modal fade" id="consentimientoModal" tabindex="-1" aria-labelledby="consentimientoModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title" id="consentimientoModalLabel">Declaración de Consentimiento Informado</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body" style="max-height: 60vh; overflow-y: auto;">
                    <div class="consentimiento-text">
                        <p class="fw-bold">Por medio de la presente, se le informa de manera clara, precisa y veraz que su participación en el presente proyecto académico, realizado por estudiantes de la Licenciatura en Enfermería de la Universidad Autónoma de Aguascalientes (UAA), es completamente libre y voluntaria.</p>
                        
                        <p>Se le garantiza que la información que usted proporcione será tratada con estricta confidencialidad, y que se respetarán en todo momento su intimidad, integridad física y bienestar psicológico.</p>
                        
                        <p>Al aceptar participar, usted manifiesta su consentimiento informado para colaborar de manera activa en el desarrollo de este procedimiento.</p>
                    </div>
                    
                    <div class="form-check mt-4">
                        <input class="form-check-input" type="checkbox" id="aceptoConsentimiento">
                        <label class="form-check-label fw-bold" for="aceptoConsentimiento">
                            He leído y acepto los términos del consentimiento informado
                        </label>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="button" class="btn btn-primary" id="btnIniciarCuestionario" disabled>Contestar Cuestionario</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal de Cierre de Sesión -->
    <div class="modal fade" id="logoutModal" tabindex="-1" aria-labelledby="logoutModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="logoutModalLabel">Confirmar cierre de sesión</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    ¿Estás seguro que deseas cerrar sesión?
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <a href="LogoutServlet" class="btn btn-danger">Cerrar Sesión</a>
                </div>
            </div>
        </div>
    </div>

    <header class="copyright-footer position-fixed top-0 start-0 p-2">
    <div class="copyright-text">
        &copy; 2025 - Noel Alonso De Luna & Tomás Abraham Hernández Rojas - Todos los derechos reservados
    </div>
</header>

    <!-- Bootstrap JS Bundle with Popper -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    
    <!-- Script para manejar el consentimiento -->
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const consentimientoModal = document.getElementById('consentimientoModal');
            const aceptoCheckbox = document.getElementById('aceptoConsentimiento');
            const btnIniciar = document.getElementById('btnIniciarCuestionario');
            
            // Habilitar/deshabilitar botón según el checkbox
            if (aceptoCheckbox && btnIniciar) {
                aceptoCheckbox.addEventListener('change', function() {
                    btnIniciar.disabled = !this.checked;
                });
                
                // Redirigir al cuestionario cuando se confirma
                btnIniciar.addEventListener('click', function() {
                    window.location.href = 'Cuestionario';
                });
            }
            
            // Reiniciar el checkbox cuando se cierra el modal
            if (consentimientoModal) {
                consentimientoModal.addEventListener('hidden.bs.modal', function () {
                    if (aceptoCheckbox) {
                        aceptoCheckbox.checked = false;
                    }
                    if (btnIniciar) {
                        btnIniciar.disabled = true;
                    }
                });
            }
        });
    </script>
    <%@include file="Contacto_Tecnico.jsp"%>
</body>
</html>