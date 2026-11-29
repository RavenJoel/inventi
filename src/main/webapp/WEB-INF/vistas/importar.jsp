<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Importar · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <h1 class="h3 fw-bold mb-3">Importar desde el tablero de Monday</h1>
    <div class="row g-4">
        <div class="col-lg-6">
            <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/importar" class="card shadow-sm">
                <div class="card-body">
                    <p>Exporta el tablero de Monday a Excel, guárdalo como <strong>CSV UTF-8</strong> y súbelo aquí.
                        Se reconocen columnas como <em>Name/Etiqueta, Número de serie, Sistema operativo, Tipo, Marca,
                        Modelo, Estado, Fecha de compra, Fin de garantía y Antivirus</em>.</p>
                    <input class="form-control mb-3" type="file" name="archivo" accept=".csv,text/csv" required>
                    <button class="btn btn-primary" type="submit"><i class="bi bi-upload"></i> Importar</button>
                </div>
            </form>
        </div>
        <c:if test="${not empty resultado}">
            <div class="col-lg-6">
                <div class="card shadow-sm">
                    <div class="card-header fw-bold">Resultado</div>
                    <div class="card-body">
                        <p class="mb-1"><span class="badge bg-success">${resultado.totalCargados}</span> equipos cargados</p>
                        <p><span class="badge bg-danger">${resultado.totalRechazados}</span> renglones rechazados</p>
                        <ul class="small">
                            <c:forEach var="r" items="${resultado.rechazados}"><li><c:out value="${r}"/></li></c:forEach>
                        </ul>
                        <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/equipos">Ver equipos</a>
                    </div>
                </div>
            </div>
        </c:if>
    </div>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
