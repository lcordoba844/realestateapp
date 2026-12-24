<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nuevo usuario | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/dashboard'/>">Volver al panel</a>
    <div class="row mt-3">
        <div class="col-md-7 col-lg-5">
            <h1 class="h3 mb-3">Nuevo usuario</h1>
            <c:if test="${param.created eq '1' and empty errorMessage}">
                <p class="alert alert-success" role="status">Usuario creado.</p>
            </c:if>
            <c:if test="${not empty errorMessage}">
                <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
            </c:if>
            <form action="<c:url value='/users/new'/>" method="post">
                <input type="hidden" name="registrationToken" value="<c:out value='${registrationToken}'/>">
                <div class="mb-3">
                    <label class="form-label" for="email">Correo electrónico</label>
                    <input class="form-control" id="email" name="email" type="email"
                           maxlength="254" autocomplete="off" required value="<c:out value='${email}'/>">
                </div>
                <div class="mb-3">
                    <label class="form-label" for="role">Rol</label>
                    <select class="form-select" id="role" name="role" required>
                        <c:forEach var="role" items="${roles}">
                            <option value="${role}" ${(empty param.role and role eq 'CLIENT') or role eq param.role ? 'selected' : ''}>${role}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="password">Contraseña</label>
                    <input class="form-control" id="password" name="password" type="password"
                           minlength="8" maxlength="128" autocomplete="new-password" required>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="passwordConfirmation">Repetí la contraseña</label>
                    <input class="form-control" id="passwordConfirmation" name="passwordConfirmation" type="password"
                           minlength="8" maxlength="128" autocomplete="new-password" required>
                </div>
                <button class="btn btn-primary" type="submit">Crear usuario</button>
            </form>
        </div>
    </div>
</main>
</body>
</html>
