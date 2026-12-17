# Evaluación Integral — NRC 4622

Proyecto base para la Evaluación Integral de Desarrollo de Aplicaciones Empresariales Avanzado. Parte de los seis ZIP entregados para S15; las claves que venían en algunos archivos de demostración se retiraron y deben configurarse localmente.

## Proyectos

| Proyecto | Tecnología | Puerto / contexto |
|---|---|---|
| `discovery-server` | Eureka Server | `8761` |
| `api-gateway` | Spring Cloud Gateway MVC | `18080` |
| `inventario-service` | Jakarta EE / WildFly / SQL Server | `8082/inventario-service` |
| `pedidos-service` | Spring Boot / MySQL | `8085` |
| `pedidos-reportes-service` | Spring Boot / MySQL + HTTP Pedidos | `8083/pedidos-reportes-service` |
| `pedidos-web-client` | Spring MVC / JSP | `8081/sistema-pedidos` |

Java 21 y Maven. WildFly 41 para Inventario. Los ZIP fuente originales están guardados localmente en `fuentes-originales/` y excluidos de Git.

## Trazabilidad de las fuentes

La rama `feature/ei-individual-nrc4622` parte del commit inicial `f88cfd002f57750367134f3f165bd8d73210c823`, que importa los seis proyectos entregados. Se retiraron credenciales demostrativas antes de guardar ese commit. El trabajo se prepara como entrega individual, según la opción indicada por el docente.

SHA-256 de los ZIP fuente originales:

| Archivo | SHA-256 |
|---|---|
| `api-gateway_ei.zip` | `111522EA793C124C3838D58D4243F2789DCB8130D79FA27538085E93F062313A` |
| `discovery-server_ei.zip` | `7DC5615734BA86F25CC8E6515AD8358C7848633DE78DEC81A8E8DACD63FC3269` |
| `inventario-service_ei.zip` | `FC7F59E223F508429FE1E7DFFF7A16587B911C9C313DEE867A6E06D819DD1DBF` |
| `pedidos-reportes-service_ei.zip` | `DE66A7E01DB61EBB500D04353A9F21A54E905826DA1A27EE34B3B35AF80A952B` |
| `pedidos-service_ei.zip` | `00F68ADC6BE4F90494A77DDEBA01B87E1AADDB72A15BD9C752DD58B239EE633F` |
| `pedidos-web-client_ei.zip` | `8E138A2C3149CD88E3D55598D4481A165123E2E38405A3F317E8D5CED46F0F8E` |

## Preparar las bases

### MySQL

En una instancia local de MySQL/MariaDB, ejecutar en orden:

1. `pedidos-service/database/00_crear_pedidosdb_mysql.sql`
2. `pedidos-service/database/pa4_revision_pedidos_mysql.sql`
3. `pedidos-service/database/02_seed_ei_test_data.sql`

El tercer script solo sustituye filas de prueba con cliente `EI Demo`. Usar exclusivamente una base de laboratorio. No ejecutar scripts de reinicio con datos reales.

Configurar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en la sesión local antes de iniciar Pedidos y Reportes. No guardar contraseñas en archivos versionados.

### SQL Server / Inventario

En SSMS, habilitar SQLCMD Mode, establecer una contraseña local para `MSSQL_APP_PASSWORD` al principio de `inventario-service/database/01_crear_inventario.sql` y ejecutarlo con una cuenta administradora. No guardar el valor local en Git.

Copiar `inventario-service/config/database.properties.example` a `config/database.properties` y configurar allí la URL, usuario y contraseña del DataSource de WildFly. El archivo local está excluido de Git.

## Variables locales

Definir sin publicarlas:

- `DB_URL`: URL JDBC de `pedidosdb`.
- `DB_USERNAME` y `DB_PASSWORD`: usuario MySQL.
- `EUREKA_URL`: por defecto `http://localhost:8761/eureka/`.
- `INVENTARIO_URL`: por defecto `http://localhost:8082/inventario-service/api/inventario`.
- `PEDIDOS_API_URL`: por defecto `http://localhost:8085`.
- `GATEWAY_URL`: por defecto `http://localhost:18080`.
- `PEDIDOS_OPERADOR_PASSWORD` y `PEDIDOS_CONSULTA_PASSWORD`: claves locales de los usuarios Web `operador` y `consulta`.
- `PEDIDOS_CONNECT_TIMEOUT_MS` y `PEDIDOS_READ_TIMEOUT_MS`: límites HTTP configurables.

## Orden de arranque

1. Iniciar MySQL y SQL Server con las bases de laboratorio preparadas.
2. Iniciar Inventario (`mvn wildfly:run`) y Discovery (`mvn spring-boot:run`).
3. Iniciar Pedidos y Reportes.
4. Iniciar Gateway y finalmente Web.
5. Confirmar las instancias `API-GATEWAY`, `PEDIDOS-SERVICE` y `PEDIDOS-REPORTES-SERVICE` en `http://localhost:8761`.

Los comandos Maven deben ejecutarse desde el directorio del proyecto correspondiente. Para cada módulo Java, ejecutar `mvn test`; para Inventario, `mvn clean test`. Para crear los artefactos, usar `mvn package` en cada módulo Spring y `mvn package` en Inventario.

## Contratos de la Evaluación Integral

- `POST /api/v1/pedidos` — registra un pedido; Pedidos reserva stock a Inventario por HTTP y persiste en MySQL.
- `POST /api/v1/pedidos/{id}/revisiones` — revisión transaccional, publicada por Gateway.
- `GET /api/v1/pedidos/revisiones?estado=PENDIENTE|REVISADO` — consulta interna del servicio Pedidos.
- `GET /api/v1/reportes/revisiones?estado=PENDIENTE|REVISADO` — consulta pública por Gateway; Reportes consume a Pedidos por HTTP.
- `GET /api/v1/reportes/estadisticas/revisiones` — totales y porcentaje calculados desde Pedidos.
- `GET /supervision/pedidos` y `POST /supervision/pedidos/{id}/revisar` — vista Web protegida con sesión, roles y CSRF.
- Gateway publica solo consultas GET de Inventario; no publica POST de reserva.
- Health: `/actuator/health` en las cinco aplicaciones Spring.

`@Transactional` protege el UPDATE y el INSERT de revisión en MySQL. No revierte una reserva HTTP ya confirmada por Inventario si luego falla la persistencia local del pedido; no se reintentan automáticamente los POST tras un timeout.
