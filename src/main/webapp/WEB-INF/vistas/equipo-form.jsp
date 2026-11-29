<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Equipo · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <h1 class="h3 fw-bold mb-3">${equipo.idEquipo eq 0 ? 'Nuevo equipo' : 'Equipo '}<c:out value="${equipo.etiqueta}"/></h1>
    <c:set var="soloLectura" value="${not sessionScope.usuario.admin or equipo.estado.nombre eq 'BAJA'}"/>
    <form method="post" action="${pageContext.request.contextPath}/equipos" class="card shadow-sm" id="formEquipo" novalidate>
        <div class="card-body row g-3">
            <input type="hidden" name="idEquipo" value="${equipo.idEquipo}">
            <div class="col-md-3"><label class="form-label" for="etiqueta">Etiqueta interna *</label>
                <input class="form-control" id="etiqueta" name="etiqueta" maxlength="20" required value="<c:out value='${equipo.etiqueta}'/>"></div>
            <div class="col-md-3"><label class="form-label" for="tipo">Tipo *</label>
                <input class="form-control" id="tipo" name="tipo" list="tipos" required value="<c:out value='${equipo.tipo}'/>">
                <datalist id="tipos"><option value="Laptop"><option value="Escritorio"><option value="Celular"><option value="Tableta"><option value="Monitor"></datalist></div>
            <div class="col-md-3"><label class="form-label" for="marca">Marca</label>
                <input class="form-control" id="marca" name="marca" value="<c:out value='${equipo.marca}'/>"></div>
            <div class="col-md-3"><label class="form-label" for="modelo">Modelo</label>
                <input class="form-control" id="modelo" name="modelo" value="<c:out value='${equipo.modelo}'/>"></div>
            <div class="col-md-4"><label class="form-label" for="numeroSerie">Número de serie *</label>
                <input class="form-control text-uppercase" id="numeroSerie" name="numeroSerie" required pattern="[A-Za-z0-9 \-]{4,40}"
                       value="<c:out value='${equipo.numeroSerie}'/>"></div>
            <div class="col-md-4"><label class="form-label" for="sistemaOperativo">Sistema operativo *</label>
                <input class="form-control" id="sistemaOperativo" name="sistemaOperativo" list="sistemas" required
                       value="<c:out value='${equipo.sistemaOperativo}'/>">
                <datalist id="sistemas"><option value="Windows 11"><option value="Windows 10"><option value="macOS"><option value="iOS"><option value="Android"></datalist></div>
            <div class="col-md-4"><label class="form-label" for="estado">Estado</label>
                <select class="form-select" id="estado" name="estado">
                    <c:forEach var="s" items="${estados}">
                        <option value="${s.nombre}" ${equipo.estado.nombre eq s.nombre ? 'selected' : ''}>${s.etiqueta}</option>
                    </c:forEach>
                </select>
                <div class="form-text">El estado «Asignado» lo pone la opción Asignar.</div></div>
            <div class="col-md-3"><label class="form-label" for="fechaCompra">Fecha de compra</label>
                <input class="form-control" type="date" id="fechaCompra" name="fechaCompra" value="${equipo.fechaCompra}"></div>
            <div class="col-md-3"><label class="form-label" for="finGarantia">Fin de garantía</label>
                <input class="form-control" type="date" id="finGarantia" name="finGarantia" value="${equipo.finGarantia}"></div>
            <div class="col-md-3"><label class="form-label" for="solucionSeguridad">Solución de seguridad</label>
                <input class="form-control" id="solucionSeguridad" name="solucionSeguridad" placeholder="Ej. Kaspersky"
                       value="<c:out value='${equipo.solucionSeguridad}'/>"></div>
            <div class="col-md-3"><label class="form-label" for="versionSeguridad">Versión</label>
                <input class="form-control" id="versionSeguridad" name="versionSeguridad" value="<c:out value='${equipo.versionSeguridad}'/>"></div>
            <div class="col-12"><label class="form-label" for="notas">Notas</label>
                <textarea class="form-control" id="notas" name="notas" rows="2"><c:out value="${equipo.notas}"/></textarea></div>
        </div>
        <div class="card-footer d-flex gap-2">
            <c:if test="${not soloLectura}">
                <button class="btn btn-success" type="submit"><i class="bi bi-save"></i> Guardar</button>
            </c:if>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/equipos">Regresar</a>
            <c:if test="${equipo.idEquipo ne 0}">
                <a class="btn btn-outline-primary ms-auto" href="${pageContext.request.contextPath}/asignaciones?equipo=${equipo.idEquipo}">
                    <i class="bi bi-person-check"></i> Asignaciones</a>
            </c:if>
        </div>
    </form>
    <c:if test="${not empty historial}">
        <h2 class="h5 fw-bold mt-4">Historial de asignaciones</h2>
        <%@include file="/WEB-INF/includes/historial.jspf"%>
    </c:if>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
<script>
    <c:if test="${soloLectura}">document.querySelectorAll('#formEquipo input, #formEquipo select, #formEquipo textarea').forEach(function (el) { el.disabled = true; });</c:if>
    // Validación en el navegador antes de enviar (la misma validación se repite en el servidor)
    document.getElementById('formEquipo').addEventListener('submit', function (ev) {
        var compra = document.getElementById('fechaCompra').value, garantia = document.getElementById('finGarantia').value;
        var gar = document.getElementById('finGarantia');
        gar.setCustomValidity(compra && garantia && garantia < compra ? 'La garantía no puede vencer antes de la compra' : '');
        if (!this.checkValidity()) { ev.preventDefault(); this.classList.add('was-validated'); }
    });
</script>
</body>
</html>
