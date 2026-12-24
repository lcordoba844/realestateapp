<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Provincias y ciudades | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/dashboard'/>">Volver al panel</a>
    <h1 class="h3 my-3">Provincias y ciudades</h1>
    <c:if test="${not empty errorMessage}">
        <p class="alert alert-danger" role="alert"><c:out value="${errorMessage}"/></p>
    </c:if>
    <c:url var="locationsUrl" value="/locations"/>
    <div class="row g-4">
        <section class="col-lg-5">
            <h2 class="h5">Provincias</h2>
            <form class="d-flex gap-2 mb-4" method="post" action="${locationsUrl}">
                <input type="hidden" name="locationToken" value="${sessionScope.locationToken}">
                <input class="form-control" name="name" aria-label="Nombre de la provincia"
                       placeholder="Nombre de la provincia" required maxlength="100">
                <button class="btn btn-primary" name="action" value="createProvince">Agregar</button>
            </form>
            <c:if test="${empty provinces}">
                <p>Agregá una provincia para poder cargar ciudades.</p>
            </c:if>
            <c:forEach items="${provinces}" var="province">
                <form class="d-flex gap-2 mb-2" method="post" action="${locationsUrl}">
                    <input type="hidden" name="locationToken" value="${sessionScope.locationToken}">
                    <input type="hidden" name="id" value="${province.id}">
                    <input class="form-control" name="name" aria-label="Nombre de la provincia"
                           value="<c:out value='${province.name}'/>" required maxlength="100">
                    <button class="btn btn-outline-primary" name="action" value="renameProvince">Guardar</button>
                    <button class="btn btn-outline-danger text-nowrap" name="action" value="deactivateProvince"
                            formnovalidate onclick="return confirm('¿Dar de baja esta provincia?')">Dar de baja</button>
                </form>
            </c:forEach>
        </section>
        <section class="col-lg-7">
            <h2 class="h5">Ciudades</h2>
            <c:if test="${not empty provinces}">
                <form class="d-flex gap-2 mb-4" method="post" action="${locationsUrl}">
                    <input type="hidden" name="locationToken" value="${sessionScope.locationToken}">
                    <select class="form-select" name="provinceId" aria-label="Provincia" required>
                        <option value="">Elegí una provincia</option>
                        <c:forEach items="${provinces}" var="province">
                            <option value="${province.id}"><c:out value="${province.name}"/></option>
                        </c:forEach>
                    </select>
                    <input class="form-control" name="name" aria-label="Nombre de la ciudad"
                           placeholder="Nombre de la ciudad" required maxlength="100">
                    <button class="btn btn-primary" name="action" value="createCity">Agregar</button>
                </form>
                <c:if test="${empty cities}">
                    <p>Todavía no hay ciudades activas.</p>
                </c:if>
            </c:if>
            <c:forEach items="${cities}" var="city">
                <form class="d-flex flex-wrap align-items-center gap-2 mb-2" method="post" action="${locationsUrl}">
                    <input type="hidden" name="locationToken" value="${sessionScope.locationToken}">
                    <input type="hidden" name="id" value="${city.id}">
                    <span class="col-3"><c:out value="${city.province.name}"/></span>
                    <input class="form-control w-auto flex-grow-1" name="name" aria-label="Nombre de la ciudad"
                           value="<c:out value='${city.name}'/>" required maxlength="100">
                    <button class="btn btn-outline-primary" name="action" value="renameCity">Guardar</button>
                    <button class="btn btn-outline-danger" name="action" value="deactivateCity"
                            formnovalidate onclick="return confirm('¿Dar de baja esta ciudad?')">Dar de baja</button>
                </form>
            </c:forEach>
        </section>
    </div>
</main>
</body>
</html>
