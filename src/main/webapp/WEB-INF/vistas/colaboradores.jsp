<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/includes/head.jspf"%>
    <title>Colaboradores · InvenTI</title>
</head>
<body>
<%@include file="/WEB-INF/includes/nav.jspf"%>
<main class="container">
    <%@include file="/WEB-INF/includes/avisos.jspf"%>
    <h1 class="h3 fw-bold mb-3">Colaboradores</h1>
    <div class="row g-4">
        <div class="col-lg-7">
            <div class="card shadow-sm">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead><tr><th>Nombre</th><th>Área</th><th>Puesto</th><th>Equipos</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="col" items="${colaboradores}">
                            <tr class="${col.activo ? '' : 'text-muted'}">
                                <td><c:out value="${col.nombre}"/><br><small class="text-muted"><c:out value="${col.correo}"/></small></td>
                                <td><c:out value="${col.area}"/></td>
                                <td><c:out value="${col.puesto}"/></td>
                                <td><span class="badge bg-primary">${col.equiposAsignados}</span></td>
                                <td><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/colaboradores?id=${col.idColaborador}">
                                    <i class="bi bi-eye"></i></a></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty colaboradores}"><tr><td colspan="5" class="text-muted p-4">No hay colaboradores registrados.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <div class="col-lg-5">
            <c:if test="${sessionScope.usuario.admin}">
                <form method="post" action="${pageContext.request.contextPath}/colaboradores" class="card shadow-sm">
                    <div class="card-header fw-bold">${colaborador.idColaborador eq 0 ? 'Nuevo colaborador' : 'Editar colaborador'}</div>
                    <div class="card-body">
                        <input type="hidden" name="idColaborador" value="${colaborador.idColaborador}">
                        <label class="form-label" for="nombre">Nombre *</label>
                        <input class="form-control mb-2" id="nombre" name="nombre" required minlength="3" value="<c:out value='${colaborador.nombre}'/>">
                        <label class="form-label" for="area">Área *</label>
                        <input class="form-control mb-2" id="area" name="area" required value="<c:out value='${colaborador.area}'/>">
                        <label class="form-label" for="puesto">Puesto</label>
                        <input class="form-control mb-2" id="puesto" name="puesto" value="<c:out value='${colaborador.puesto}'/>">
                        <label class="form-label" for="correo">Correo *</label>
                        <input class="form-control mb-2" type="email" id="correo" name="correo" required value="<c:out value='${colaborador.correo}'/>">
                        <div class="form-check"><input class="form-check-input" type="checkbox" id="activo" name="activo"
                            ${colaborador.activo ? 'checked' : ''}><label class="form-check-label" for="activo">Activo</label></div>
                    </div>
                    <div class="card-footer d-flex gap-2">
                        <button class="btn btn-success" type="submit"><i class="bi bi-save"></i> Guardar</button>
                        <c:if test="${colaborador.idColaborador ne 0}">
                            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/colaboradores">Nuevo</a>
                        </c:if>
                    </div>
                </form>
            </c:if>
        </div>
    </div>
    <c:if test="${colaborador.idColaborador ne 0}">
        <h2 class="h5 fw-bold mt-4">Equipos que ha tenido <c:out value="${colaborador.nombre}"/></h2>
        <c:choose>
            <c:when test="${empty historial}"><p class="text-muted">No tiene asignaciones registradas.</p></c:when>
            <c:otherwise><%@include file="/WEB-INF/includes/historial.jspf"%></c:otherwise>
        </c:choose>
    </c:if>
</main>
<%@include file="/WEB-INF/includes/pie.jspf"%>
</body>
</html>
