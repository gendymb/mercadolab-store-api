# MercadoLab Store API

Proyecto personal de práctica: API REST para una tienda virtual con administración de catálogo, usuarios y roles, transacciones, pagos, estadísticas y carga de imágenes.

## Tecnologías

- Java 17 y Spring Boot 3
- PostgreSQL y Flyway
- Redis para caché
- JWT y Spring Security
- Integraciones opcionales con Stripe, AWS S3 y SMTP

## Configuración

La aplicación carga configuración desde variables de entorno (o un archivo `.env` local, que no debe subirse). Consulta `src/main/resources/application.properties` para ver la lista completa. El arranque normal requiere PostgreSQL y Redis; pagos, correo e imágenes requieren además credenciales propias de Stripe, SMTP y AWS.

## Ejecutar

Con Java 17 instalado y las variables configuradas:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La API escucha en el puerto 8080. Las migraciones de Flyway se aplican al iniciar.

> Los scripts de migración de esta versión incluyen datos de ejemplo anonimizados y cambios de identidad. Úsala con una base de datos nueva; no la conectes a una base existente que haya ejecutado migraciones anteriores.

## Alcance

Este repositorio es una implementación de hobby con fines educativos. No incluye un frontend ni credenciales de servicios externos.

