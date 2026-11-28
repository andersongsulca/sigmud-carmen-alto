# SIGMUD — Sistema de Gestión Municipal Distrital

Municipalidad Distrital de Carmen Alto · Huamanga · Ayacucho · Perú

Aplicación web completa construida con **Java 17 + Spring Boot 3.2**, **Thymeleaf + Bootstrap 5**
y base de datos **PostgreSQL** (con perfiles alternativos para **MySQL 8** y **H2**),
lista para ejecutarse en **Visual Studio Code**.

---

## 0. Arranque rápido (PostgreSQL, configuración por defecto)

`src/main/resources/application.properties` ya apunta a:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/sigmud_carmenalto
spring.datasource.username=postgres
spring.datasource.password=root
```

Con eso, solo falta **crear la base una vez** (PostgreSQL no la crea solo):

```bat
psql -U postgres -p 5433 -c "CREATE DATABASE sigmud_carmenalto"
```

y arrancar. El esquema y los datos de prueba los carga
[`src/main/resources/db/schema-postgres.sql`](src/main/resources/db/schema-postgres.sql)
en cada inicio (idempotente, `CREATE TABLE IF NOT EXISTS` + `WHERE NOT EXISTS`).
Para importar el SQL a mano, usa [`database/SIGMUD_POSTGRES.sql`](database/SIGMUD_POSTGRES.sql),
que además crea la base.

**Importante:** los `ENUM` de MySQL se tradujeron a `VARCHAR + CHECK`, que es lo que
escribe Hibernate con `@Enumerated(EnumType.STRING)`; no necesitas crear tipos enum.

Otros perfiles disponibles:

| Perfil | Base | Cómo |
|---|---|---|
| *(sin perfil)* | PostgreSQL 5433 / `sigmud_carmenalto` | `java -jar target\sigmud-1.0.0.jar` |
| `mysql` | MySQL 8 en 3306 | `--spring.profiles.active=mysql` |
| `h2` | H2 en archivo `./data` (cero instalación) | `--spring.profiles.active=h2` |

---

## 1. Requisitos previos

| Componente | Versión mínima | Comentario |
|---|---|---|
| JDK | 17 | El proyecto también compila y se probó con JDK 26 |
| Apache Maven | 3.8+ | El *Extension Pack for Java* ya incluye uno |
| MySQL Community Server | 8.0 | Usuario con permisos de creación de BD |
| Visual Studio Code | 1.85+ | — |

### Extensiones de VS Code recomendadas
Se incluyen en [`.vscode/extensions.json`](.vscode/extensions.json). Instálalas desde la barra lateral
de Extensiones (Ctrl+Shift+X):

- **Extension Pack for Java** (`vscjava.vscode-java-pack`) — incluye Maven, debugger, test runner y soporte Lombok.
- **Spring Boot Extension Pack** (`vmware.vscode-spring-boot`) — IntelliSense para `application.properties`, dashboard de Runners.

---

## 2. Crear la base de datos

1. Abre MySQL Workbench (o `mysql -u root -p` desde la terminal).
2. Ejecuta:
   ```sql
   CREATE DATABASE IF NOT EXISTS sigmud_carmenalto
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. El resto lo crea el propio proyecto: al arrancar, Spring Boot ejecuta
   [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql),
   que contiene todos los `CREATE TABLE` y los `INSERT` de prueba. Es un script
   idempotente (`IF NOT EXISTS` e `INSERT IGNORE`), así que puede correr varias veces.

> Si prefieres crear las tablas manualmente, ejecuta el contenido de `schema.sql`
> en una consola de MySQL apuntando a la base `sigmud_carmenalto`.

### Importar todo de una sola vez (recomendado si ya tienes MySQL)

Usa el script autónomo [`database/SIGMUD_MYSQL_8.sql`](database/SIGMUD_MYSQL_8.sql):
crea la base `sigmud_carmenalto`, las 9 tablas, los datos de prueba y al final
muestra un conteo de registros por tabla.

```bat
mysql -u root -p < database\SIGMUD_MYSQL_8.sql
```

o en MySQL Workbench: **File → Open SQL Script → SIGMUD_MYSQL_8.sql → Execute (rayo)**.
Es el mismo contenido que `src/main/resources/db/schema.sql` más el `CREATE DATABASE`/`USE`,
por lo que importar no choca con la carga automática de Spring Boot (todo es idempotente).

---

## 2-bis. Ejecutar SIGMUD sin instalar MySQL (perfil `h2`)

Si no tienes MySQL a mano, el proyecto trae un perfil que usa una base H2 en archivo
(`./data/sigmud`) con modo MySQL y carga el mismo `schema.sql`:

```bat
java -jar target\sigmud-1.0.0.jar --spring.profiles.active=h2
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

- App: `http://localhost:8080/login` (usuario `admin` / `admin123`).
- Datos de la BD en vivo: `http://localhost:8080/h2-console` → JDBC URL
  `jdbc:h2:file:./data/sigmud`, usuario `sa`, contraseña vacía.
- Para volver a los datos de fábrica: detén la app y borra la carpeta `data/`.
- Si 8080 estuviera ocupado por otra app tuya, fuerza otro puerto con `--server.port=8081`
  en lugar de detener la otra aplicación.

### Saber qué proceso ocupa 8080

```bat
powershell -NoProfile -ExecutionPolicy Bypass -File tools\puertos.ps1
```

Muestra el PID y la línea de comando del dueño del puerto y todos los `java.exe` activos
(así no matas por error el servidor de lenguaje de VS Code/STS).

---

## 2-ter. Si el arranque falla

| Mensaje | Causa | Solución |
|---|---|---|
| `Port 8080 was already in use` | Otro servicio (otra app Spring Boot, por ejemplo) ya toma el puerto | Arranca con `--server.port=8081` o libera el puerto |
| `Failed to determine a suitable driver class` / `ClassNotFoundException: org.postgresql.Driver` | `application.properties` apunta a otra base (PostgreSQL/otro proyecto) | Deja `spring.datasource.url=jdbc:mysql://localhost:3306/sigmud_carmenalto...` y `driver-class-name=com.mysql.cj.jdbc.Driver`, o usa el perfil `h2` |
| `Access denied for user 'root'@'localhost` | Contraseña de MySQL distinta | Ajusta `spring.datasource.username` / `password` |
| `Communications link failure` | MySQL detenido | Inicia el servicio `MySQL80` |

---

## 3. Configurar credenciales de MySQL

Edita [`src/main/resources/application.properties`](src/main/resources/application.properties)
y ajusta:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sigmud_carmenalto?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD_DE_MYSQL
```

---

## 4. Abrir el proyecto en VS Code

1. `File → Open Folder...` y selecciona la carpeta `sigmud/`.
2. Espera a que el **Language Server for Java** indexe el proyecto (barra inferior,
   progreso `Importing projects…`). La primera vez descarga dependencias desde Maven Central.
3. Verás la estructura en el *Java Projects* (esquina inferior derecha).

---

## 5. Ejecutar la aplicación

Tienes tres formas equivalentes:

### a) Ejecutar/Depurar (F5)
Pulsa **F5** o `Run and Debug → SIGMUD (Spring Boot)`. VS Code lanza
[`SigmudApplication`](src/main/java/com/carmenalto/sigmud/SigmudApplication.java) con Tomcat embebido.

### b) Tarea de Maven
`Terminal → Run Task… → Maven: spring-boot:run`
o desde una terminal dentro del proyecto:
```bash
mvn spring-boot:run
```

### c) Empaquetar y ejecutar el JAR
```bash
mvn clean package
java -jar target/sigmud-1.0.0.jar
```

Cuando aparezca en la consola:
```
==================================================
 SIGMUD iniciado correctamente
 URL: http://localhost:8080
 Usuario: admin  /  Clave: admin123
==================================================
```
Abre el navegador en <http://localhost:8080>.

---

## 6. Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `mesapartes` | `mesa123` | MESA_PARTES |
| `rentas` | `rentas123` | RENTAS |
| `fiscalizacion` | `fiscal123` | FISCALIZACION |
| `almacen` | `almacen123` | ALMACEN |

Un usuario se **bloquea automáticamente** tras 3 intentos fallidos de inicio de sesión
(contraseña incorrecta). El reinicio es por cuenta nueva o reiniciando la aplicación.

---

## 7. Módulos funcionales

| # | Módulo | Ruta |
|---|---|---|
| 1 | Login | `/login` |
| 2 | Contribuyentes y vecinos | `/contribuyentes` |
| 3 | Trámite documentario | `/tramites` |
| 4 | Reclamos y emergencias | `/reclamos` (cola AJAX cada 10 s) |
| 5 | Citas | `/citas` |
| 6 | Mercado | `/mercado` |
| 7 | Almacén | `/almacen` |
| 8 | Reportes | `/reportes` |
| 9 | Listados y clasificación | `/listados` |
| — | Dashboard | `/dashboard` |

---

## 8. Pruebas unitarias de humo

```bash
mvn test
```
El [`SigmudApplicationTests`](src/test/java/com/carmenalto/sigmud/SigmudApplicationTests.java)
levanta el contexto sobre **H2 en memoria** (perfil `test`) y verifica que todas las
vistas rendericen sin errores. No requiere MySQL instalado.

---

## 9. Estructura del proyecto

```
sigmud/
├── .vscode/
│   ├── extensions.json
│   ├── launch.json
│   ├── settings.json
│   └── tasks.json
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/carmenalto/sigmud/
    │   │   ├── SigmudApplication.java
    │   │   ├── config/             # WebConfig, SessionInterceptor, Constantes
    │   │   ├── controlador/        # 10 controladores MVC
    │   │   ├── dto/                # OcupacionSectorDTO
    │   │   ├── excepcion/          # 6 excepciones + GlobalExceptionHandler
    │   │   ├── modelo/             # 9 entidades + 10 enums
    │   │   ├── repositorio/        # 9 Spring Data JPA repositories
    │   │   ├── servicio/           # 8 servicios de negocio (@Transactional)
    │   │   └── util/               # Validador (regex DNI/RUC/teléfono)
    │   └── resources/
    │       ├── application.properties
    │       ├── db/schema.sql       # DDL + datos semilla
    │       ├── static/
    │       │   ├── css/app.css     # Identidad municipal (azul y dorado)
    │       │   └── js/app.js       # DataTables, SweetAlert2, AJAX cola
    │       └── templates/
    │           ├── layout.html     # Fragmentos: head, navbar, sidebar, footer, scripts
    │           ├── login.html
    │           ├── dashboard.html
    │           ├── error.html
    │           ├── contribuyentes/{lista,form}.html
    │           ├── tramites/{lista,form}.html
    │           ├── reclamos/{lista,form}.html
    │           ├── citas/{lista,form}.html
    │           ├── mercado/{index,asignar,puesto_form}.html
    │           ├── almacen/{index,movimiento,material_form}.html
    │           ├── reportes/index.html
    │           └── listados/index.html
    └── test/
        ├── java/…/SigmudApplicationTests.java
        └── resources/application-test.properties
```

---

## 10. Reglas de negocio implementadas

- **Módulo 1 — Login**
  Sesión HTTP + interceptor (`SessionInterceptor`), 3 intentos máximo, bloqueo automático,
  redirección por rol.
- **Módulo 2 — Contribuyentes**
  DNI `^[0-9]{8}$`, RUC `^[0-9]{11}$`, teléfono `^9[0-9]{8}$` (validados en `Validador.java`
  y anotaciones `@Pattern`). Baja lógica (`estado = false`) y reactivación.
- **Módulo 5 — Citas**
  **Regla crítica**: `CitaService.existeChoque` impide duplicar funcionario + fecha + hora
  (excluyendo canceladas). Además hay verificación AJAX en el formulario
  (`GET /citas/verificarChoque`).
- **Módulo 6 — Mercado**
  `MercadoService.asignarPuesto` y `liberarPuesto` son `@Transactional`: si una operación
  falla, se revierten las dos.
- **Módulo 7 — Almacén**
  `AlmacenService.registrarMovimiento` lanza `StockInsuficienteException` si una SALIDA
  supera el stock disponible, y la transacción completa se revierte.
- **Módulo 9 — Listados**
  `Material implements Comparable` (orden natural por nombre) + `Comparator` en
  `ListadoController` para reclamos por prioridad y citas por fecha/hora.

---

## 11. Troubleshooting

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Cannot find symbol getX()` al compilar | Lombok no se procesa | Verifica que `pom.xml` tenga `annotationProcessorPaths` con `lombok` y `<proc>full</proc>` (ya está). En VS Code, reinstala el **Extension Pack for Java**. |
| `Access denied for user 'root'@'localhost'` | Contraseña incorrecta | Ajusta `spring.datasource.password` en `application.properties`. |
| `Unknown database 'sigmud_carmenalto'` | No se creó la BD | La URL ya incluye `createDatabaseIfNotExist=true`; usa un usuario MySQL con permiso `CREATE`. |
| `Public Key Retrieval is not allowed` | MySQL 8 + caching_sha2_password | La URL ya incluye `allowPublicKeyRetrieval=true`. |
| Puerto 8080 ocupado | Otra app usa el puerto | Cambia `server.port=8080` en `application.properties`. |
| El sidebar o estilos se ven raros | Caché del navegador | Recarga con Ctrl+Shift+R. |

---

© 2026 Municipalidad Distrital de Carmen Alto — Huamanga · Ayacucho · Perú.
