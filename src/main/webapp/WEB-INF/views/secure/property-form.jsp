<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Propiedad | Gestión de alquileres</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
<main class="container py-5">
    <a href="<c:url value='/property'/>">Volver a propiedades</a>
    <h1 class="h3 my-3">${empty property ? 'Nueva propiedad' : 'Editar propiedad'}</h1>
    <form class="row g-3" action="<c:url value='/property'/>" method="post">
        <input type="hidden" name="action" value="${empty property ? 'save' : 'update'}">
        <c:if test="${not empty property}">
            <input type="hidden" name="id" value="${property.id}">
        </c:if>
        <div class="col-md-8">
            <label class="form-label" for="title">Título</label>
            <input class="form-control" id="title" name="title" maxlength="150" required
                   value="<c:out value='${property.title}'/>">
        </div>
        <div class="col-md-4">
            <label class="form-label" for="propertyType">Tipo de propiedad</label>
            <select class="form-select" id="propertyType" name="propertyType" required>
                <option value="">Seleccioná un tipo</option>
                <c:forEach var="type" items="${types}">
                    <option value="${type}" ${type eq property.propertyType ? 'selected' : ''}>
                        ${type eq 'HOUSE' ? 'Casa' : type eq 'APARTMENT' ? 'Departamento' : type eq 'COMMERCIAL' ? 'Comercial' : 'Terreno'}
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-12">
            <label class="form-label" for="description">Descripción</label>
            <textarea class="form-control" id="description" name="description"><c:out value="${property.description}"/></textarea>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="address">Dirección</label>
            <input class="form-control" id="address" name="address" maxlength="200" required
                   value="<c:out value='${property.address}'/>">
        </div>
        <div class="col-md-3">
            <label class="form-label" for="floor">Piso</label>
            <input class="form-control" id="floor" name="floor" maxlength="20" value="<c:out value='${property.floor}'/>">
        </div>
        <div class="col-md-3">
            <label class="form-label" for="unit">Unidad</label>
            <input class="form-control" id="unit" name="unit" maxlength="20" value="<c:out value='${property.unit}'/>">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="cityId">Ciudad</label>
            <select class="form-select" id="cityId" name="cityId" required>
                <option value="">Seleccioná una ciudad</option>
                <c:forEach var="city" items="${cities}">
                    <option value="${city.id}" ${city.id eq property.city.id ? 'selected' : ''}>
                        <c:out value="${city.name}"/> (<c:out value="${city.province.name}"/>)
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="ownerId">Propietario</label>
            <select class="form-select" id="ownerId" name="ownerId" required>
                <option value="">Seleccioná un propietario</option>
                <c:forEach var="owner" items="${owners}">
                    <option value="${owner.id}" ${owner.id eq property.owner.id ? 'selected' : ''}>
                        <c:out value="${owner.firstName}"/> <c:out value="${owner.lastName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="price">Alquiler mensual (ARS)</label>
            <input class="form-control" type="number" id="price" name="price" min="0" step="0.01" required
                   value="${property.price}">
        </div>
        <div class="col-md-6">
            <label class="form-label" for="maintenanceFee">Expensas de referencia (ARS)</label>
            <input class="form-control" type="number" id="maintenanceFee" name="maintenanceFee" min="0" step="0.01"
                   value="${property.maintenanceFee}">
        </div>
        <div class="col-md-4">
            <label class="form-label" for="rooms">Ambientes</label>
            <input class="form-control" type="number" id="rooms" name="rooms" min="0" required value="${property.rooms}">
        </div>
        <div class="col-md-4">
            <label class="form-label" for="bedrooms">Dormitorios</label>
            <input class="form-control" type="number" id="bedrooms" name="bedrooms" min="0" required value="${property.bedrooms}">
        </div>
        <div class="col-md-4">
            <label class="form-label" for="bathrooms">Baños</label>
            <input class="form-control" type="number" id="bathrooms" name="bathrooms" min="0" required value="${property.bathrooms}">
        </div>
        <div class="col-12 form-check ms-3">
            <input class="form-check-input" type="checkbox" id="parking" name="parking" value="true"
                   ${property.parking ? 'checked' : ''}>
            <label class="form-check-label" for="parking">Cochera</label>
        </div>
        <div class="col-12">
            <button class="btn btn-primary" type="submit">Guardar propiedad</button>
        </div>
    </form>
</main>
</body>
</html>
