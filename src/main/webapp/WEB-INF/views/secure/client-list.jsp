<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Clientes | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/dashboard'/>">Volver al panel</a>
    <div class="d-flex justify-content-between align-items-center my-3">
        <h1 class="h3">Clientes</h1>
        <a class="btn btn-primary" href="<c:url value='/clients?action=create'/>">Nuevo cliente</a>
    </div>
    <c:if test="${not empty errorMessage}">
        <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
    </c:if>
    <c:choose>
        <c:when test="${empty clients}">
            <p>Todavía no hay clientes activos. Registrá un cliente para asignarlo como propietario.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-striped align-middle">
                    <thead>
                    <tr><th>Apellido y nombre</th><th>DNI</th><th>Correo electrónico</th><th>Teléfono</th><th>Acciones</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="client" items="${clients}">
                        <tr>
                            <td><c:out value="${client.lastName}"/>, <c:out value="${client.firstName}"/></td>
                            <td><c:out value="${client.dni}"/></td>
                            <td><c:out value="${client.email}" default="—"/></td>
                            <td><c:out value="${client.phone}" default="—"/></td>
                            <td>
                                <form class="d-flex gap-2" action="<c:url value='/clients'/>" method="post"
                                      onsubmit="return confirm('¿Dar de baja a este cliente?')">
                                    <input type="hidden" name="clientToken" value="${sessionScope.clientToken}">
                                    <input type="hidden" name="id" value="${client.id}">
                                    <a class="btn btn-sm btn-outline-primary" href="<c:url value='/clients?action=edit&id=${client.id}'/>">Editar</a>
                                    <button class="btn btn-sm btn-outline-danger text-nowrap" name="action" value="deactivate">Dar de baja</button>
                                </form>
                            </td>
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
