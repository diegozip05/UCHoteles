# UCHoteles

Aplicación web para reservar habitaciones en los hoteles de una cadena. Práctica 3 de Procesos de la Ingeniería Software (Universidad de Cantabria).

Autor: Diego Alonso Laguillo

## Módulos

| Módulo | Qué tiene | Empaquetado |
|---|---|---|
| `UCHotelesCommon` | Clases del dominio (entidades JPA), interfaces de negocio y DAO, excepciones y `persistence.xml` | jar |
| `UCHotelesBusiness` | Capa de negocio: `GestionHoteles` y `GestionReservas` | ejb |
| `UCHotelesDAO` | Capa de persistencia: `HotelesDAO`, `ReservasDAO` y carga de datos iniciales | ejb |
| `UCHotelesWeb` | Capa de presentación (Jakarta Faces): caso de uso Reservar y página del gerente | war |
| `UCHotelesEAR` | Junta todo en `UCHoteles.ear` | ear |

## Requisitos

- Java 21 y Maven 3.9
- GlassFish 7
- MySQL Server 8.0.30
- MySQL Connector/J 8.0.30 (`mysql-connector-java-8.0.30.jar`)
- Google Chrome (solo para las pruebas de Selenium)

## 1. Base de datos

Crear la base de datos vacía. Las tablas las crea JPA al desplegar.

```sql
CREATE DATABASE uchoteles;
```

## 2. Configurar GlassFish

Copiar `mysql-connector-java-8.0.30.jar` a `glassfish7/glassfish/lib` y arrancar GlassFish. Desde `glassfish7/bin`:

```
asadmin start-domain
```

Crear el pool de conexiones (cambiar `PASSWORD` por la contraseña de `root` de MySQL) y el recurso JDBC:

```
asadmin create-jdbc-connection-pool --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource --restype javax.sql.DataSource --property "user=root:password=PASSWORD:serverName=localhost:portNumber=3306:databaseName=uchoteles:useSSL=false:serverTimezone=Europe/Madrid" UCHotelesPool
asadmin ping-connection-pool UCHotelesPool
asadmin create-jdbc-resource --connectionpoolid UCHotelesPool jdbc/UCHoteles
```

## 3. Usuarios y roles

La aplicación tiene un rol, `GERENTE`. La parte de reservar es pública. Crear los usuarios en el realm `file` (pide la contraseña dos veces):

```
asadmin create-file-user --groups GERENTE gerente1
asadmin create-file-user --groups USUARIOS usuario1
```

- `gerente1`: gerente, puede entrar en la zona del gerente.
- `usuario1`: no es gerente, sirve para comprobar que se le deniega el acceso (403).

Los grupos se llaman igual que los roles, así que se activa el mapeo automático grupo → rol:

```
asadmin set configs.config.server-config.security-service.activate-default-principal-to-role-mapping=true
asadmin restart-domain
```

## 4. Compilar y desplegar

Desde la carpeta del proyecto:

```
mvn clean install
```

Esto compila todo y ejecuta las pruebas unitarias y de integración. Después, desde `glassfish7/bin`:

```
asadmin deploy --force=true <ruta del proyecto>/UCHotelesEAR/target/UCHoteles.ear
```

MySQL tiene que estar encendido al desplegar, porque es cuando JPA crea las tablas. Al desplegar se cargan los datos de prueba (hoteles Bahía y Mirador y las reservas R1 y R2) si no estaban ya.

## 5. Usar la aplicación

- Reservar (público): http://localhost:8080/UCHoteles/
- Zona del gerente (pide usuario y contraseña, va por HTTPS): https://localhost:8181/UCHoteles/gerente.xhtml

El navegador avisa de que el certificado no es seguro porque GlassFish usa uno autofirmado para desarrollo. Hay que aceptarlo.

## 6. Pruebas

| Pruebas | Clase | Cómo se ejecutan |
|---|---|---|
| Unitarias de negocio (9) | `GestionHotelesTest` | `mvn clean install` |
| Unitarias del DAO (4) | `ReservasDAOTest` | `mvn clean install` (base de datos H2 en memoria) |
| Integración negocio + DAO (4) | `GestionHotelesIntegracionTest` | `mvn clean install` (H2 en memoria) |
| Aceptación con Selenium (3) | `ReservarSeleniumIT` | A mano desde el IDE, con la aplicación desplegada |

Antes de lanzar las pruebas de Selenium hay que dejar en la base de datos solo los datos iniciales:

```sql
USE uchoteles;
DELETE FROM reservastipohabitacion WHERE Reserva_FK > 2;
DELETE FROM reservas WHERE id > 2;
```

El plan de pruebas completo está en el informe final.