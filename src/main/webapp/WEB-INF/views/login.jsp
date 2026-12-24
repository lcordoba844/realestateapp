<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <section class="card shadow-sm">
                <div class="card-body p-4">
                    <h1 class="h3 mb-4">Iniciar sesión</h1>
                    <c:if test="${not empty errorMessage}">
                        <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
                    </c:if>
                    <form action="<c:url value='/Login'/>" method="post">
                        <div class="mb-3">
                            <label class="form-label" for="email">Correo electrónico</label>
                            <input class="form-control" id="email" name="email" type="email"
                                   autocomplete="username" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="password">Contraseña</label>
                            <input class="form-control" id="password" name="password" type="password"
                                   autocomplete="current-password" required>
                        </div>
                        <button class="btn btn-primary" type="submit">Ingresar</button>
                    </form>
                </div>
            </section>
        </div>
    </div>
</main>
</body>
</html>
