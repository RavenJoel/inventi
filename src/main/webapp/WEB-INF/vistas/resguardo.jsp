<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Resguardo ${a.idAsignacion} · InvenTI</title>
</head>
<body class="bg-white">
<main class="container py-4" style="max-width: 800px;">
    <div class="no-imprimir mb-3 d-flex gap-2">
        <button class="btn btn-primary" onclick="window.print()"><i class="bi bi-printer"></i> Imprimir o guardar como PDF</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/asignaciones?equipo=${a.idEquipo}">Regresar</a>
    </div>
    <div class="d-flex justify-content-between align-items-start border-bottom pb-2 mb-4">
        <div><h1 class="h4 fw-bold mb-0">Resguardo de equipo de cómputo</h1>
            <div class="text-muted">Element Alliance · Tecnologías de la información</div></div>
        <div class="text-end small">Folio <strong>RES-${a.idAsignacion}</strong><br>${a.fechaEntregaTexto}</div>
    </div>
    <h2 class="h6 fw-bold">Datos del colaborador</h2>
    <table class="table table-sm table-bordered">
        <tr><th style="width: 30%;">Nombre</th><td><c:out value="${a.colaboradorNombre}"/></td></tr>
        <tr><th>Área</th><td><c:out value="${a.colaboradorArea}"/></td></tr>
        <tr><th>Puesto</th><td><c:out value="${a.colaboradorPuesto}"/></td></tr>
    </table>
    <h2 class="h6 fw-bold mt-4">Datos del equipo</h2>
    <table class="table table-sm table-bordered">
        <tr><th style="width: 30%;">Etiqueta</th><td><c:out value="${a.equipoEtiqueta}"/></td></tr>
        <tr><th>Equipo</th><td><c:out value="${a.equipoDescripcion}"/></td></tr>
        <tr><th>Número de serie</th><td><c:out value="${a.equipoSerie}"/></td></tr>
        <tr><th>Sistema operativo</th><td><c:out value="${a.equipoSistema}"/></td></tr>
        <tr><th>Estado al entregar</th><td><c:out value="${a.estadoEntrega}"/></td></tr>
    </table>
    <p class="mt-4" style="text-align: justify;">Recibo el equipo descrito en las condiciones indicadas y me comprometo a usarlo
        exclusivamente para actividades de la empresa, a cuidarlo y a devolverlo al área de TI cuando me sea solicitado o al
        terminar mi relación laboral. Cualquier falla, pérdida o robo lo reportaré de inmediato al área de TI.</p>
    <div class="row text-center" style="margin-top: 80px;">
        <div class="col-6"><div class="border-top pt-2 mx-4">Entrega<br><strong><c:out value="${a.entregadoPor}"/></strong><br>Soporte técnico de TI</div></div>
        <div class="col-6"><div class="border-top pt-2 mx-4">Recibe<br><strong><c:out value="${a.colaboradorNombre}"/></strong><br>Colaborador</div></div>
    </div>
</main>
</body>
</html>
