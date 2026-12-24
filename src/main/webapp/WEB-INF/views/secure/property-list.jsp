<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_AR"/>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Propiedades | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/dashboard'/>">Volver al panel</a>
    <div class="d-flex justify-content-between align-items-center my-3">
        <h1 class="h3 mb-0">Propiedades</h1>
        <a class="btn btn-primary" href="<c:url value='/property?action=create'/>">Nueva propiedad</a>
    </div>
    <c:choose>
        <c:when test="${empty properties}">
            <p>Todavía no hay propiedades registradas.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-striped">
                    <thead>
                    <tr><th>Propiedad</th><th>Dirección</th><th>Ciudad</th><th>Propietario</th><th>Alquiler</th><th>Acción</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="property" items="${properties}">
                        <c:url var="editUrl" value="/property">
                            <c:param name="action" value="edit"/>
                            <c:param name="id" value="${property.id}"/>
                        </c:url>
                        <tr>
                            <td><c:out value="${property.title}"/></td>
                            <td><c:out value="${property.address}"/></td>
                            <td><c:out value="${property.city.name}"/></td>
                            <td><c:out value="${property.owner.firstName}"/> <c:out value="${property.owner.lastName}"/></td>
                            <td>ARS <fmt:formatNumber value="${property.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td><a href="<c:out value='${editUrl}'/>">Editar</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
