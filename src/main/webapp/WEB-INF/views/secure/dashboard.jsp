<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Panel | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <h1 class="h3">Gestión de alquileres</h1>
    <p><c:out value="${sessionScope.userEmail}"/> · <c:out value="${sessionScope.userRole}"/></p>
    <c:if test="${sessionScope.userRole eq 'ADMIN'}">
        <p><a href="<c:url value='/users/new'/>">Nuevo usuario</a></p>
    </c:if>
    <c:if test="${sessionScope.userRole eq 'ADMIN' or sessionScope.userRole eq 'MANAGER'}">
        <p><a href="<c:url value='/clients'/>">Gestionar clientes</a></p>
        <p><a href="<c:url value='/rentals'/>">Gestionar alquileres</a></p>
        <p><a href="<c:url value='/property'/>">Gestionar propiedades</a></p>
        <p><a href="<c:url value='/locations'/>">Provincias y ciudades</a></p>
    </c:if>
    <form action="<c:url value='/logout'/>" method="post">
        <button class="btn btn-outline-secondary" type="submit">Cerrar sesión</button>
    </form>
</main>
</body>
</html>
