<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Algo salió mal · InvenTI</title>
</head>
<body>
<main class="container py-5 text-center">
    <div class="display-1 text-muted"><i class="bi bi-exclamation-octagon"></i></div>
    <c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}"/>
    <h1 class="h3 fw-bold">
        <c:choose>
            <c:when test="${codigo eq 403}">No tienes permiso para esta acción</c:when>
            <c:when test="${codigo eq 404}">No encontramos lo que buscas</c:when>
            <c:otherwise>Ocurrió un error inesperado</c:otherwise>
        </c:choose>
    </h1>
    <p class="text-muted"><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/tablero">Ir al tablero</a>
</main>
</body>
</html>
