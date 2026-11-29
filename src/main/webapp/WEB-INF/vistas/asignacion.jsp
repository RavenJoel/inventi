<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Asignaciones · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <h1 class="h3 fw-bold mb-1">Asignaciones de <c:out value="${equipo.etiqueta}"/></h1>
    <p class="text-muted"><c:out value="${equipo.descripcion}"/> · Serie <code><c:out value="${equipo.numeroSerie}"/></code> ·
        <span class="badge bg-${equipo.estado.color}">${equipo.estado.etiqueta}</span></p>
    <div class="row g-4">
        <c:choose>
            <c:when test="${not empty activa}">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-primary">
                        <div class="card-header fw-bold"><i class="bi bi-person-check"></i> Asignación activa</div>
                        <div class="card-body">
                            <p class="mb-1"><strong><c:out value="${activa.colaboradorNombre}"/></strong> ·
                                <c:out value="${activa.colaboradorArea}"/></p>
                            <p class="text-muted small">Entregado el ${activa.fechaEntregaTexto} por <c:out value="${activa.entregadoPor}"/></p>
                            <a class="btn btn-sm btn-outline-secondary mb-3" target="_blank"
                               href="${pageContext.request.contextPath}/resguardo?id=${activa.idAsignacion}">
                                <i class="bi bi-file-earmark-text"></i> Ver resguardo</a>
                            <c:if test="${sessionScope.usuario.admin}">
                                <form method="post" action="${pageContext.request.contextPath}/asignaciones">
                                    <input type="hidden" name="accion" value="devolver">
                                    <input type="hidden" name="idEquipo" value="${equipo.idEquipo}">
                                    <input type="hidden" name="idAsignacion" value="${activa.idAsignacion}">
                                    <label class="form-label" for="estadoDevolucion">Estado en que se recibe</label>
                                    <input class="form-control mb-2" id="estadoDevolucion" name="estadoDevolucion"
                                           placeholder="Ej. Buen estado, con cargador" required>
                                    <div class="form-check mb-3">
                                        <input class="form-check-input" type="checkbox" id="requiereReparacion" name="requiereReparacion">
                                        <label class="form-check-label" for="requiereReparacion">Requiere reparación</label>
                                    </div>
                                    <button class="btn btn-warning" type="submit"><i class="bi bi-box-arrow-in-left"></i> Registrar devolución</button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:when test="${puedeAsignarse and sessionScope.usuario.admin}">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-success">
                        <div class="card-header fw-bold"><i class="bi bi-box-arrow-right"></i> Asignar a un colaborador</div>
                        <div class="card-body">
                            <form method="post" action="${pageContext.request.contextPath}/asignaciones">
                                <input type="hidden" name="accion" value="asignar">
                                <input type="hidden" name="idEquipo" value="${equipo.idEquipo}">
                                <label class="form-label" for="idColaborador">Colaborador *</label>
                                <select class="form-select mb-2" id="idColaborador" name="idColaborador" required>
                                    <option value="">Selecciona…</option>
                                    <c:forEach var="col" items="${colaboradores}">
                                        <option value="${col.idColaborador}"><c:out value="${col.nombre}"/> — <c:out value="${col.area}"/></option>
                                    </c:forEach>
                                </select>
                                <label class="form-label" for="estadoEntrega">Estado en que se entrega</label>
                                <input class="form-control mb-3" id="estadoEntrega" name="estadoEntrega"
                                       placeholder="Ej. Nuevo, con cargador y funda">
                                <button class="btn btn-success" type="submit"><i class="bi bi-check-lg"></i> Asignar y generar resguardo</button>
                            </form>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="col-lg-6"><div class="alert alert-secondary">Este equipo no está disponible para asignarse
                    (estado: ${equipo.estado.etiqueta}).</div></div>
            </c:otherwise>
        </c:choose>
    </div>
    <h2 class="h5 fw-bold mt-4">Historial del equipo</h2>
    <c:choose>
        <c:when test="${empty historial}"><p class="text-muted">Este equipo todavía no se ha asignado.</p></c:when>
        <c:otherwise><%@include file="/WEB-INF/includes/historial.jspf"%></c:otherwise>
    </c:choose>
    <a class="btn btn-outline-secondary mt-3" href="${pageContext.request.contextPath}/equipos">Regresar a equipos</a>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
