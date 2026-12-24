# Real Estate App

Aplicación web Java 25 con Servlets, JSP, JSTL y PostgreSQL.

## Desarrollo local

Desde la raíz del repositorio, iniciá PostgreSQL y empaquetá la aplicación.

```sh
docker compose -f infra/postgres/docker-compose.yaml up -d --wait
mvn clean package
```

Con Homebrew y Colima, usá `docker-compose` en lugar de `docker compose` si
tu instalación tiene el comando independiente. Maven descarga el driver JDBC
`org.postgresql:postgresql` y lo incluye en el WAR.

Compose crea la base `realestate` e inicializa un volumen nuevo con
`infra/postgres/schema.sql`. PostgreSQL escucha en `127.0.0.1:5434`. Para aplicar el
esquema a un volumen existente, ejecutá lo siguiente.

```sh
docker compose -f infra/postgres/docker-compose.yaml exec -T postgres \
  psql -v ON_ERROR_STOP=1 -U realestate -d realestate < infra/postgres/schema.sql
```

## Alta de usuarios

Desplegá `target/realestateapp.war` en Tomcat 10.1 o publicá el proyecto Maven
desde Eclipse. Abrí <http://localhost:8080/realestateapp/Login> e ingresá con
la cuenta `ADMIN` configurada en PostgreSQL. Desde **Nuevo usuario**, un `ADMIN`
puede dar de alta cuentas con rol `ADMIN`, `MANAGER` o `CLIENT`.

## Configuración de la conexión

Tomcat acepta `REALESTATE_DB_URL`, `REALESTATE_DB_USER` y
`REALESTATE_DB_PASSWORD`. Si usás `REALESTATE_DB_PORT` para cambiar el puerto
de Compose, ajustá también el puerto de `REALESTATE_DB_URL`.
