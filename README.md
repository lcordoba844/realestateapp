# Real Estate App

Aplicación web Java 25 con Servlets, JSP, JSTL y PostgreSQL.

## Desarrollo local

Desde la raíz del repositorio, iniciá PostgreSQL y empaquetá la aplicación.

```sh
docker compose up -d --wait
mvn clean package
```

Con la instalación de Docker de Homebrew y Colima también podés ejecutar
`docker-compose up -d --wait` si el subcomando `docker compose` no está habilitado.

Desplegá `target/realestateapp.war` en Tomcat 10.1 o publicá el proyecto Maven
desde Eclipse. Abrí <http://localhost:8080/realestateapp/Login>.

Compose mantiene los datos en un volumen y publica PostgreSQL solo en
`127.0.0.1:5434`.

Si creaste el volumen con una revisión anterior que solo tenía autenticación,
aplicá el catálogo de propiedades sobre esa misma base.

```sh
docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U realestate -d realestate < database/03-property.sql
```

Tomcat acepta las variables `REALESTATE_DB_URL`, `REALESTATE_DB_USER` y
`REALESTATE_DB_PASSWORD` para otras bases. Si usás `REALESTATE_DB_PORT` para cambiar
el puerto de Compose, ajustá también el puerto de `REALESTATE_DB_URL`.
