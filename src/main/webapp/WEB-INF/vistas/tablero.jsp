<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Tablero · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <h1 class="h3 fw-bold mb-0">Tablero del inventario</h1>
        <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/equipos">
            <input class="form-control" type="search" name="q" placeholder="Serie, etiqueta o colaborador" aria-label="Buscar">
            <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i></button>
        </form>
    </div>
    <div class="row g-3 mb-4">
        <div class="col-6 col-lg">
            <div class="card tarjeta-dato shadow-sm h-100"><div class="card-body">
                <div class="text-muted small">Total de equipos</div><div class="numero">${total}</div></div></div>
        </div>
        <c:forEach var="e" items="${porEstado}">
            <div class="col-6 col-lg">
                <div class="card tarjeta-dato shadow-sm h-100"><div class="card-body">
                    <div class="text-muted small"><c:out value="${e.key}"/></div><div class="numero">${e.value}</div></div></div>
            </div>
        </c:forEach>
    </div>
    <div class="row g-4">
        <div class="col-lg-5">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold"><i class="bi bi-windows"></i> Equipos activos por sistema operativo</div>
                <ul class="list-group list-group-flush">
                    <c:forEach var="s" items="${porSistema}">
                        <li class="list-group-item d-flex justify-content-between"><c:out value="${s.key}"/>
                            <span class="badge bg-primary rounded-pill">${s.value}</span></li>
                    </c:forEach>
                    <c:if test="${empty porSistema}"><li class="list-group-item text-muted">Sin equipos registrados.</li></c:if>
                </ul>
            </div>
        </div>
        <div class="col-lg-7">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold"><i class="bi bi-shield-exclamation"></i>
                    Garantías que vencen en los próximos ${diasAviso} días</div>
                <div class="table-responsive">
                    <table class="table table-sm mb-0">
                        <thead><tr><th>Etiqueta</th><th>Equipo</th><th>Asignado a</th><th>Vence</th></tr></thead>
                        <tbody>
                        <c:forEach var="e" items="${garantias}">
                            <tr><td><a href="${pageContext.request.contextPath}/equipos?accion=ver&id=${e.idEquipo}"><c:out value="${e.etiqueta}"/></a></td>
                                <td><c:out value="${e.descripcion}"/></td>
                                <td><c:out value="${empty e.colaboradorActual ? '—' : e.colaboradorActual}"/></td>
                                <td class="text-danger fw-bold">${e.finGarantiaTexto}</td></tr>
                        </c:forEach>
                        <c:if test="${empty garantias}"><tr><td colspan="4" class="text-muted">No hay garantías por vencer.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <div class="col-12">
            <div class="card shadow-sm">
                <div class="card-header fw-bold"><i class="bi bi-arrow-left-right"></i> Últimos movimientos</div>
                <div class="table-responsive">
                    <table class="table table-sm mb-0">
                        <thead><tr><th>Equipo</th><th>Colaborador</th><th>Entrega</th><th>Devolución</th></tr></thead>
                        <tbody>
                        <c:forEach var="a" items="${recientes}">
                            <tr><td><c:out value="${a.equipoEtiqueta}"/> · <c:out value="${a.equipoDescripcion}"/></td>
                                <td><c:out value="${a.colaboradorNombre}"/></td>
                                <td>${a.fechaEntregaTexto}</td>
                                <td>${a.activa ? '<span class="badge bg-primary">Activa</span>' : a.fechaDevolucionTexto}</td></tr>
                        </c:forEach>
                        <c:if test="${empty recientes}"><tr><td colspan="4" class="text-muted">Todavía no hay asignaciones.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
