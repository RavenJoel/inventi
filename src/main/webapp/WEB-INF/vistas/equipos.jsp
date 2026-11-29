<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Equipos · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <h1 class="h3 fw-bold mb-0">Equipos</h1>
        <c:if test="${sessionScope.usuario.admin}">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/equipos?accion=nuevo">
                <i class="bi bi-plus-lg"></i> Nuevo equipo</a>
        </c:if>
    </div>
    <form class="row g-2 mb-3" method="get" action="${pageContext.request.contextPath}/equipos">
        <div class="col-md-6"><input class="form-control" type="search" name="q" value="<c:out value='${q}'/>"
                                     placeholder="Buscar por etiqueta, serie, marca, modelo o colaborador"></div>
        <div class="col-md-3">
            <select class="form-select" name="estado">
                <option value="">Todos los estados</option>
                <c:forEach var="s" items="${estados}">
                    <option value="${s.nombre}" ${estadoFiltro eq s.nombre ? 'selected' : ''}>${s.etiqueta}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Buscar</button></div>
    </form>
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead><tr><th>Etiqueta</th><th>Equipo</th><th>Serie</th><th>Sistema</th><th>Seguridad</th>
                    <th>Estado</th><th>Asignado a</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="e" items="${equipos}">
                    <tr>
                        <td class="fw-bold"><c:out value="${e.etiqueta}"/></td>
                        <td><c:out value="${e.descripcion}"/></td>
                        <td><code><c:out value="${e.numeroSerie}"/></code></td>
                        <td><c:out value="${e.sistemaOperativo}"/></td>
                        <td><c:out value="${empty e.solucionSeguridad ? 'Sin registrar' : e.solucionSeguridad}"/></td>
                        <td><span class="badge bg-${e.estado.color}">${e.estado.etiqueta}</span></td>
                        <td><c:out value="${empty e.colaboradorActual ? '—' : e.colaboradorActual}"/></td>
                        <td class="text-nowrap">
                            <a class="btn btn-sm btn-outline-secondary" title="Ver o editar"
                               href="${pageContext.request.contextPath}/equipos?accion=ver&id=${e.idEquipo}"><i class="bi bi-pencil"></i></a>
                            <a class="btn btn-sm btn-outline-primary" title="Asignaciones"
                               href="${pageContext.request.contextPath}/asignaciones?equipo=${e.idEquipo}"><i class="bi bi-person-check"></i></a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty equipos}"><tr><td colspan="8" class="text-muted p-4">No se encontraron equipos.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
    <p class="text-muted small mt-2">${equipos.size()} equipo(s)</p>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
