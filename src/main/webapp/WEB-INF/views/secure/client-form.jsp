<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cliente | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/clients'/>">Volver a clientes</a>
    <h1 class="h3 my-3">${empty client.id ? 'Nuevo cliente' : 'Editar cliente'}</h1>
    <c:if test="${not empty errorMessage}">
        <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
    </c:if>
    <form class="row g-3" method="post" action="<c:url value='/clients'/>">
        <input type="hidden" name="clientToken" value="${sessionScope.clientToken}">
        <input type="hidden" name="action" value="${empty client.id ? 'create' : 'update'}">
        <c:if test="${not empty client.id}">
            <input type="hidden" name="id" value="${client.id}">
        </c:if>
        <div class="col-md-6">
            <label class="form-label" for="firstName">Nombre</label>
            <input class="form-control" type="text" name="firstName" id="firstName" maxlength="100" required
                   value="<c:out value='${client.firstName}'/>">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="lastName">Apellido</label>
            <input class="form-control" type="text" name="lastName" id="lastName" maxlength="100" required
                   value="<c:out value='${client.lastName}'/>">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="dni">DNI</label>
            <input class="form-control" type="text" name="dni" id="dni" maxlength="20" inputmode="numeric" pattern="[0-9]+" required
                   value="<c:out value='${client.dni}'/>">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="phone">Teléfono (opcional)</label>
            <input class="form-control" type="tel" name="phone" id="phone" maxlength="50"
                   value="<c:out value='${client.phone}'/>">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="email">Correo electrónico (opcional)</label>
            <input class="form-control" type="email" name="email" id="email" maxlength="254"
                   value="<c:out value='${client.email}'/>">
        </div>
        <div class="col-12">
            <button class="btn btn-primary" type="submit">Guardar cliente</button>
        </div>
    </form>
</main>
</body>
</html>
