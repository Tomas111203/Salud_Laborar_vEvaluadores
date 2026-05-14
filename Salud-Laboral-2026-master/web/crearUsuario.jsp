<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de Usuarios</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="shortcut icon" href="img/favicon.ico">
    <!-- jQuery (necesario para los modales y AJAX) -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <!-- Estilos UAA -->
    <style>
        :root {
            --uaa-blue: #092660;
            --uaa-gold: #FFD700;
            --uaa-light-blue: #e6f0ff;
            --uaa-dark-blue: #071d4d;
        }

        body.bg-light-blue {
            background-color: var(--uaa-light-blue);
            min-height: 100vh;
            display: flex;
            align-items: center;
        }

        .card.border-uaa {
            border: 2px solid var(--uaa-blue);
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
        }

        .card-header.uaa-header {
            background-color: var(--uaa-blue);
            color: white;
            border-bottom: 3px solid var(--uaa-gold);
            padding: 1.5rem;
        }

        .card-header h3 {
            font-size: 1.75rem;
            font-weight: 700;
            letter-spacing: 1px;
            margin-bottom: 0;
        }

        .btn-uaa-primary {
            background-color: var(--uaa-blue);
            border-color: var(--uaa-blue);
            color: white;
            font-weight: 500;
            transition: all 0.3s ease;
            padding: 0.75rem;
        }

        .btn-uaa-primary:hover {
            background-color: var(--uaa-dark-blue);
            border-color: var(--uaa-dark-blue);
            color: white;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
        }

        .form-control {
            border: 1px solid #ced4da;
            transition: border-color 0.3s ease;
            padding: 0.75rem;
        }

        .form-control:focus {
            border-color: var(--uaa-blue);
            box-shadow: 0 0 0 0.25rem rgba(9, 38, 96, 0.25);
        }

        .form-label {
            color: var(--uaa-blue);
            font-size: 1.1rem;
            font-weight: 500;
        }

        .user-table {
            max-height: 400px;
            overflow-y: auto;
            border: 1px solid #dee2e6;
            border-radius: 8px;
        }

        .table {
            margin-bottom: 0;
        }

        .table thead th {
            background-color: var(--uaa-blue);
            color: white;
            position: sticky;
            top: 0;
            z-index: 10;
        }

        .badge-profesor {
            background-color: var(--uaa-gold);
            color: var(--uaa-dark-blue);
        }

        .badge-estudiante {
            background-color: #0DCAF0;
            color: white;
        }

        .badge-activo {
            background-color: #28a745;
        }

        .badge-inactivo {
            background-color: #dc3545;
        }

        .section-title {
            color: var(--uaa-blue);
            border-bottom: 2px solid var(--uaa-gold);
            padding-bottom: 0.5rem;
            margin-bottom: 1.5rem;
            font-weight: 600;
        }

        .btn-action {
            padding: 0.25rem 0.5rem;
            font-size: 0.875rem;
            margin: 0 2px;
        }

        @media (max-width: 992px) {
            .responsive-columns {
                flex-direction: column;
            }
            
            .responsive-columns > div {
                width: 100% !important;
                margin-bottom: 2rem;
            }
        }
        
        body {
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            align-items: stretch;
        }

        body > .container {
            flex: 1;
            padding-top: 3rem;
            padding-bottom: 0;
        }

        .contact-footer {
            width: 100%;
            padding: 20px 15px;
            background-color: var(--uaa-light-blue);
            font-size: 0.9rem;
            color: var(--uaa-blue);
        }
    </style>
</head>
<body class="bg-light-blue">
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-xl-10">
                <div class="card border-uaa">
                    <div class="card-header uaa-header text-center">
                        <h3 class="mb-0">Gestión de Usuarios</h3>
                    </div>
                    
                    <div class="card-body p-4">
                        <div class="row responsive-columns">
                            <!-- Columna de creación -->
                            <div class="col-md-6 pe-md-4">
                                <h4 class="section-title">Crear Nuevo Usuario</h4>
                                
                                <c:if test="${not empty error}">
                                    <div class="alert alert-danger alert-dismissible fade show">
                                        ${error}
                                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                    </div>
                                </c:if>
                                
                                <c:if test="${not empty success}">
                                    <div class="alert alert-success alert-dismissible fade show">
                                        ${success}
                                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                    </div>
                                </c:if>
                                
                                <form action="AdminUsuarioServlet" method="POST">
                                    <div class="mb-4">
                                        <label for="username" class="form-label">Nombre de Usuario</label>
                                        <input type="text" class="form-control" id="username" name="username" required>
                                    </div>
                                    
                                    <div class="mb-4">
                                        <label for="password" class="form-label">Contraseña</label>
                                        <input type="password" class="form-control" id="password" name="password" required>
                                    </div>
                                    
                                    <div class="mb-4">
                                        <label class="form-label">Rol</label>
                                        <select class="form-select" name="role" required>
                                            <option value="estudiante">Estudiante</option>
                                            <option value="maestro">Profesor</option>
                                        </select>
                                    </div>
                                    
                                    <button type="submit" class="btn btn-uaa-primary w-100 py-3 mb-3">
                                        <i class="bi bi-person-plus"></i> Crear Usuario
                                    </button>
                                </form>
                            </div>
                            
                            <!-- Columna de lista de usuarios -->
                            <div class="col-md-6 ps-md-4">
                                <h4 class="section-title">Usuarios Registrados</h4>
                                <div class="user-table">
                                    <table class="table table-hover">
                                        <thead>
                                            <tr>
                                                <th>Usuario</th>
                                                <th>Rol</th>
                                                <th>Estado</th>
                                                <th>Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="usuario" items="${usuarios}">
                                                <tr id="row-${usuario.id}">
                                                    <td style="word-wrap: break-word; word-break: break-word; max-width: 150px; min-width: 120px;">${usuario.username}</td>
                                                    <td>
                                                        <span class="badge ${usuario.rol eq 'maestro' ? 'badge-profesor' : 'badge-estudiante'}">
                                                            ${usuario.rol eq 'maestro' ? 'Profesor' : 'Estudiante'}
                                                        </span>
                                                    </td>
                                                    <td>
                                                        <span class="badge ${usuario.activo eq 'Activo' ? 'badge-activo' : 'badge-inactivo'}">
                                                            ${usuario.activo}
                                                        </span>
                                                    </td>
                                                    <td>
                                                        <button type="button" class="btn btn-warning btn-action" 
                                                                onclick="mostrarModalModificar('${usuario.id}', '${usuario.username}', '${usuario.rol}', '${usuario.activo}')">
                                                            <i class="bi bi-pencil"></i>
                                                        </button>
                                                        <button type="button" class="btn btn-danger btn-action" 
                                                                onclick="confirmarEliminacion('${usuario.id}')">
                                                            <i class="bi bi-trash"></i>
                                                        </button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>
                        
                        <div class="text-center mt-4">
                            <a href="menu.jsp" class="btn btn-secondary px-4 py-2">
                                <i class="bi bi-arrow-left"></i> Volver al Menú
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal para modificar usuario -->
    <div class="modal fade" id="modalModificar" tabindex="-1" aria-labelledby="modalModificarLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="modalModificarLabel">Modificar Usuario</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <form id="formModificar">
                        <input type="hidden" id="idUsuarioModificar" name="id">
                        <div class="mb-3">
                            <label for="usernameModificar" class="form-label">Nombre de Usuario</label>
                            <input type="text" class="form-control" id="usernameModificar" name="username" required>
                        </div>
                        <div class="mb-3">
                            <label for="rolModificar" class="form-label">Rol</label>
                            <select class="form-select" id="rolModificar" name="role" required>
                                <option value="estudiante">Estudiante</option>
                                <option value="maestro">Profesor</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label for="passwordModificar" class="form-label">Nueva Contraseña (dejar vacío para no cambiar)</label>
                            <input type="password" class="form-control" id="passwordModificar" name="password" placeholder="Opcional">
                        </div>
                        <div class="mb-3 form-check">
                            <input type="checkbox" class="form-check-input" id="activoModificar" name="activo">
                            <label class="form-check-label" for="activoModificar">Activo</label>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="button" class="btn btn-primary" onclick="confirmarModificacion()">Guardar Cambios</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap JS Bundle with Popper -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    
    <!-- Scripts para manejar las acciones -->
    <script>
        // Función para mostrar modal de modificación
        function mostrarModalModificar(id, username, rol, activo) {
            $('#idUsuarioModificar').val(id);
            $('#usernameModificar').val(username);
            $('#rolModificar').val(rol.toLowerCase());
            $('#activoModificar').prop('checked', activo === 'Activo');
            
            // Mostrar el modal usando Bootstrap 5
            var modal = new bootstrap.Modal(document.getElementById('modalModificar'));
            modal.show();
        }

        // Función para confirmar modificación
        function confirmarModificacion() {
            if (confirm('¿Está seguro que desea guardar los cambios en este usuario?')) {
                const id = $('#idUsuarioModificar').val();
                const username = $('#usernameModificar').val();
                const role = $('#rolModificar').val();
                const password = $('#passwordModificar').val();
                const activo = $('#activoModificar').is(':checked');
                $.ajax({
                    url: 'AdminUsuarioServlet',
                     type: 'PUT',
                    contentType: 'application/json',
                    data: JSON.stringify({
                        id: id,
                        username: username,
                        password: password,
                        role: role,
                        activo: activo
                    }),
                    success: function() {
                        location.reload();
                    },
                    error: function(xhr) {
                        alert('Error al modificar el usuario: ' + xhr.responseText);
                    }
                });
            }
        }

        // Función para confirmar eliminación
        function confirmarEliminacion(id) {
            if (confirm('¿Está seguro que desea eliminar este usuario? Esta acción no se puede deshacer.')) {
                $.ajax({
                    url: 'AdminUsuarioServlet?id=' + id,
                    type: 'DELETE',
                    success: function() {
                        // Eliminar la fila de la tabla sin recargar
                        $('#row-' + id).remove();
                    },
                    error: function() {
                        alert('Error al eliminar el usuario');
                    }
                });
            }
        }
    </script>
    <%@include file="Contacto_Tecnico.jsp"%>
</body>
</html>