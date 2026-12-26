<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_AR"/>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Alquileres | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <c:url var="url" value="/rentals"/>
    <c:choose>
        <c:when test="${empty rental}">
            <a href="<c:url value='/dashboard'/>">Volver al panel</a>
            <h1 class="h3 my-3">Gestionar alquileres</h1>
        </c:when>
        <c:otherwise>
            <a href="${url}">Volver a alquileres</a>
            <h1 class="h3 my-3"><c:out value="${rental.property.title}"/></h1>
            <p><c:out value="${rental.property.address}"/> · <c:out value="${rental.tenant.firstName}"/>
                <c:out value="${rental.tenant.lastName}"/> · ${rental.startDate} a ${rental.endDate}</p>
        </c:otherwise>
    </c:choose>
    <c:if test="${not empty errorMessage}">
        <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
    </c:if>
    <c:choose>
        <c:when test="${empty rental}">
            <h2 class="h5">Nuevo contrato</h2>
            <c:choose>
                <c:when test="${empty properties or empty tenants}">
                    <p>Para crear un contrato necesitás una propiedad fuera de mantenimiento y un cliente activo como inquilino.</p>
                </c:when>
                <c:otherwise>
                    <form class="card card-body mb-4" method="post" action="${url}">
                        <input type="hidden" name="rentalToken" value="${sessionScope.rentalToken}">
                        <input type="hidden" name="action" value="create">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label" for="propertyId">Propiedad</label>
                                <select class="form-select" id="propertyId" name="propertyId" required>
                                    <option value="">Elegí una propiedad</option>
                                    <c:forEach items="${properties}" var="p">
                                        <option value="${p.id}" ${param.propertyId eq p.id.toString() ? 'selected' : ''}>
                                            <c:out value="${p.title}"/> · <c:out value="${p.address}"/>
                                            ${p.status eq 'RENTED' ? '(alquilada actualmente)' : ''}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="tenantId">Inquilino</label>
                                <select class="form-select" id="tenantId" name="tenantId" required>
                                    <option value="">Elegí un cliente</option>
                                    <c:forEach items="${tenants}" var="tenant">
                                        <option value="${tenant.id}" ${param.tenantId eq tenant.id.toString() ? 'selected' : ''}>
                                            <c:out value="${tenant.lastName}"/>, <c:out value="${tenant.firstName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="startDate">Inicio</label>
                                <input class="form-control" type="date" id="startDate" name="startDate"
                                       value="<c:out value='${param.startDate}'/>" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="endDate">Último día incluido</label>
                                <input class="form-control" type="date" id="endDate" name="endDate"
                                       value="<c:out value='${param.endDate}'/>" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="monthlyRent">Alquiler mensual inicial (ARS)</label>
                                <input class="form-control" type="number" id="monthlyRent" name="monthlyRent"
                                       min="0.01" max="999999999999.99" step="0.01" required value="<c:out value='${param.monthlyRent}'/>">
                            </div>
                            <div class="col-12"><button class="btn btn-primary">Crear contrato</button></div>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
            <h2 class="h5 mt-4">Contratos</h2>
            <c:if test="${empty rentals}"><p>Todavía no hay alquileres registrados.</p></c:if>
            <c:forEach items="${rentals}" var="item">
                <article class="card card-body mb-2">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div>
                            <strong><c:out value="${item.property.title}"/></strong> · <c:out value="${item.property.address}"/>
                            <div><c:out value="${item.tenant.firstName}"/> <c:out value="${item.tenant.lastName}"/>
                                · ${item.startDate} a ${item.endDate}
                                · ${today.isBefore(item.startDate) ? 'Próximo' : today.isAfter(item.endDate) ? 'Finalizado' : 'Vigente'}
                            </div>
                        </div>
                        <a class="btn btn-outline-primary" href="${url}?id=${item.id}">Ver tarifas</a>
                    </div>
                </article>
            </c:forEach>
        </c:when>
        <c:otherwise>
            <c:if test="${not today.isBefore(rental.startDate) and not today.isAfter(rental.endDate) and not empty currentRate}">
                <p class="fs-5">Alquiler vigente: ARS <fmt:formatNumber value="${currentRate.monthlyRent}" minFractionDigits="2"/></p>
            </c:if>
            <c:if test="${canSchedule}">
                <form class="card card-body mb-4" method="post" action="${url}">
                    <input type="hidden" name="rentalToken" value="${sessionScope.rentalToken}">
                    <input type="hidden" name="id" value="${rental.id}">
                    <input type="hidden" name="action" value="rate">
                    <input type="hidden" name="period" value="${nextPeriod}">
                    <label class="form-label" for="monthlyRent">Nuevo alquiler mensual en ARS desde ${nextPeriod}</label>
                    <div class="d-flex gap-2 flex-wrap">
                        <input class="form-control w-auto" type="number" id="monthlyRent" name="monthlyRent"
                               min="0.01" max="999999999999.99" step="0.01" required>
                        <button class="btn btn-primary">Programar cambio</button>
                    </div>
                    <small class="mt-2">El importe actual se conserva hasta fin de mes.</small>
                </form>
            </c:if>
            <h2 class="h5">Historial de tarifas</h2>
            <table class="table">
                <thead><tr><th>Desde</th><th>Alquiler mensual (ARS)</th><th>Estado</th></tr></thead>
                <tbody>
                <c:forEach items="${rates}" var="rate">
                    <tr>
                        <td>${rate.effectivePeriod}</td>
                        <td><fmt:formatNumber value="${rate.monthlyRent}" minFractionDigits="2"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${today.isAfter(rental.endDate)}">Histórica</c:when>
                                <c:when test="${today.isBefore(rental.startDate) or rate.effectivePeriod.isAfter(currentPeriod)}">Programada</c:when>
                                <c:when test="${rate.id eq currentRate.id}">Vigente</c:when>
                                <c:otherwise>Histórica</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
