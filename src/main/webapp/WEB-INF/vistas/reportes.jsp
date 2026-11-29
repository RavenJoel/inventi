<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Reportes · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <h1 class="h3 fw-bold mb-0">Reportes</h1>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/reportes?exportar=csv">
            <i class="bi bi-file-earmark-excel"></i> Exportar inventario a Excel</a>
    </div>
    <div class="row g-4">
        <c:forEach var="bloque" items="${['porEstado','porSistema','porSeguridad','porArea']}">
            <div class="col-md-6">
                <div class="card shadow-sm h-100">
                    <div class="card-header fw-bold">
                        <c:choose>
                            <c:when test="${bloque eq 'porEstado'}"><i class="bi bi-flag"></i> Equipos por estado</c:when>
                            <c:when test="${bloque eq 'porSistema'}"><i class="bi bi-windows"></i> Equipos activos por sistema operativo</c:when>
                            <c:when test="${bloque eq 'porSeguridad'}"><i class="bi bi-shield-check"></i> Equipos por solución de seguridad</c:when>
                            <c:otherwise><i class="bi bi-diagram-3"></i> Equipos asignados por área</c:otherwise>
                        </c:choose>
                    </div>
                    <ul class="list-group list-group-flush">
                        <c:forEach var="r" items="${requestScope[bloque]}">
                            <li class="list-group-item d-flex justify-content-between"><c:out value="${r.key}"/>
                                <span class="badge bg-primary rounded-pill">${r.value}</span></li>
                        </c:forEach>
                        <c:if test="${empty requestScope[bloque]}"><li class="list-group-item text-muted">Sin datos.</li></c:if>
                    </ul>
                </div>
            </div>
        </c:forEach>
    </div>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
