<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Iniciar sesión · InvenTI</title>
</head>
<body>
<div class="container-fluid">
    <div class="row min-vh-100">
        <div class="col-md-6 panel-inventi text-white p-5 d-flex flex-column justify-content-center">
            <div class="display-5 fw-bold mb-3"><i class="bi bi-pc-display-horizontal"></i> InvenTI</div>
            <p class="fs-5">Inventario de equipos de TI de Element Alliance.</p>
            <ul class="list-unstyled mt-3">
                <li class="mb-2"><i class="bi bi-check2-circle"></i> Equipos, colaboradores y garantías en un solo lugar</li>
                <li class="mb-2"><i class="bi bi-check2-circle"></i> Historial de asignaciones y resguardos</li>
                <li><i class="bi bi-check2-circle"></i> Reportes por sistema operativo, área y seguridad</li>
            </ul>
        </div>
        <div class="col-md-6 d-flex align-items-center justify-content-center p-4 p-md-5">
            <div style="width: 100%; max-width: 380px;">
                <h2 class="fw-bold mb-1">Iniciar sesión</h2>
                <p class="text-muted mb-4">Ingresa con tu usuario y contraseña.</p>
                <c:if test="${param.salida eq '1'}">
                    <div class="alert alert-info py-2 small">Cerraste sesión correctamente.</div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="alert alert-danger py-2 small"><i class="bi bi-exclamation-triangle-fill"></i>
                        <c:out value="${error}"/></div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/login" id="formLogin" novalidate>
                    <div class="mb-3">
                        <label for="nombreUsuario" class="form-label">Usuario</label>
                        <input type="text" class="form-control" id="nombreUsuario" name="nombreUsuario"
                               value="<c:out value='${nombreUsuario}'/>" required autofocus autocomplete="username">
                    </div>
                    <div class="mb-4">
                        <label for="contrasena" class="form-label">Contraseña</label>
                        <input type="password" class="form-control" id="contrasena" name="contrasena" required
                               autocomplete="current-password">
                    </div>
                    <button type="submit" class="btn btn-primary w-100"><i class="bi bi-box-arrow-in-right"></i> Entrar</button>
                </form>
            </div>
        </div>
    </div>
</div>
<script>
    // Validación en el navegador: no se envía el formulario con campos vacíos
    document.getElementById('formLogin').addEventListener('submit', function (ev) {
        if (!this.checkValidity()) { ev.preventDefault(); this.classList.add('was-validated'); }
    });
</script>
</body>
</html>
