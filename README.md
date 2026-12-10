# TP Grupal OO2 2026 - Epicentro Gourmet (Hito 2: Spring Boot)

**Número de grupo:** 02

## Integrantes

| Nombre y Apellido | Usuario GitHub |
|---|---|
| Juan Domenighetti | Juandome11 |
| Mariano Augusto Ribe | MarioArcade |
| Nahuel Portel | nahuelp22 |
| Richart Chaves | richarttttt |

## Diagrama de clases

[docs/Diagrama_Clases_Hito2.pdf](docs/Diagrama_Clases_Hito2.pdf) (iteración del diagrama del Hito 1: se suman `Costo`, `User` y `UserRole`; `Staff` deja de ser abstracta y `FoodTrack` suma `requiereConexionElectrica`).

## Tecnologías

Java 17 · Spring Boot 3.3 · Maven · MySQL · Spring Data JPA · Spring Security · Thymeleaf · OpenPDF · JavaMail · springdoc-openapi (Swagger).

## Pasos para correr la aplicación

1. **Requisitos:** JDK 17 o superior y MySQL en `localhost:3306`. No hace falta instalar Maven (se usa el wrapper `mvnw`).
2. **Base de datos:** no hace falta crearla a mano; la URL incluye `createDatabaseIfNotExist=true` y Hibernate crea las tablas (`ddl-auto=update`).
3. **Variables de entorno:**

   | Variable | Para qué | Ejemplo |
   |---|---|---|
   | `DB_URL` | conexión a MySQL | `jdbc:mysql://localhost:3306/bd_epicentro_gourmet_hito2?createDatabaseIfNotExist=true&serverTimezone=America/Argentina/Buenos_Aires` |
   | `DB_USERNAME` | usuario de MySQL | `root` |
   | `DB_PASSWORD` | contraseña de MySQL | `root` |
   | `MAIL_USERNAME` | cuenta que envía los mails | `micuenta@gmail.com` |
   | `MAIL_PASSWORD` | contraseña de **aplicación** de esa cuenta | (16 caracteres de Google) |
   | `MAIL_HOST` / `MAIL_PORT` | opcionales, por defecto `smtp.gmail.com` / `587` | |

   > No usar `USERNAME` como nombre de variable: en Windows ya existe y trae el usuario del sistema.
   > Sin credenciales de mail la aplicación funciona igual: el alta de empleados se completa y avisa que no pudo enviar el mail.

4. **Primer arranque** (crea las tablas):
   ```
   ./mvnw spring-boot:run          (Windows: .\mvnw.cmd spring-boot:run)
   ```
5. **Datos de prueba:** con la aplicación ya iniciada una vez, correr [scripts/datos_prueba.sql](scripts/datos_prueba.sql) en MySQL Workbench (o `mysql -uroot -p < scripts/datos_prueba.sql`). Se puede volver a correr cuando se quiera: borra y recarga todo.
6. Abrir http://localhost:8080

### Usuarios de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Responsable (Food Truck "Parrilla Don Mario") | `resp.parrilla` | `resp123` |
| Responsable (Puesto "Dulces del Sur") | `resp.dulces` | `resp123` |
| Responsable (Food Truck "Parrilla del Otono", festival ya terminado) | `resp.otono` | `resp123` |
| Empleado (cocinero) | `lucia.cocina@epicentro.test` | `emp123` |
| Empleado (cajero) | `marcos.caja@epicentro.test` | `emp123` |
| Empleado con historial en 2 festivales (Lucía: Otoño y Primavera) | `lucia.cocina@epicentro.test` | `emp123` |

### Tests

`./mvnw test` corre los tests unitarios de la lógica de negocio: liquidación de haberes (incluye los dos ejemplos numéricos de la consigna), cálculo de canon y validaciones de carga.

## Casos de uso implementados y responsables

Base grupal inicial (Hito 2), subida directo a `main`:

| Caso de uso | Rol | Responsable | PR |
|---|---|---|---|
| Ver festivales en la página de inicio | público | Juandome11 | base inicial |
| Login / logout con roles | todos | Juandome11 | base inicial |
| Registro de Unidad de Venta con su Responsable (genera el usuario) | público | Juandome11 | base inicial |
| Alta de empleados con envío de mail (usuario + contraseña generada) | Responsable | Juandome11 | base inicial |
| Modificación y baja lógica de empleados, reactivación, filtros por varios atributos | Responsable | Juandome11 | base inicial |
| Alta y listado de platos | Responsable | Juandome11 | base inicial |
| Cálculo de canon (Food Truck / Puesto) | Responsable | Juandome11 | base inicial |
| Reporte de recaudación (`ReporteVentaDTO`) | Responsable | Juandome11 | base inicial |
| Ver festivales y unidades de venta de un festival | Administrador | Juandome11 | base inicial |
| Ver festival y unidad actual, historial de festivales/unidades en los que trabajó con el sueldo de cada uno, y descarga del recibo en PDF por festival | Empleado | Juandome11 | base inicial |
| Reasignación de un empleado que ya trabajó en un festival anterior (conserva su usuario y no se le envía otro mail) | Responsable | Juandome11 | base inicial |

Casos de uso individuales (2 por integrante, cada uno en su rama `CUFuncionalidadNombreApellido` + Pull Request):

| Caso de uso | Rol | Responsable | PR |
|---|---|---|---|
| Ranking de Unidades por recaudación de un festival | Administrador | MarioArcade | [PR #1](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/1) |
| Unidades con Mayor Canon (`ReporteMayoresCanonDTO`, parámetro `x`) | Administrador | MarioArcade | [PR #1](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/1) |
| Alta de festival con sus costos (valida que el período sea válido) | Administrador | MarioArcade | [PR #4](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/4) |
| Rentabilidad Neta de una unidad en un festival | Responsable | nahuelp22 | [PR #2](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/2) |
| Rentabilidad Neta entre dos fechas | Responsable | nahuelp22 | [PR #2](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/2) |
| Plato Estrella (`PlatoDTO`) con ranking de platos | Administrador | richarttttt | [PR #3](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/3) |
| Carga de pedidos con validación de fecha | Responsable | richarttttt | [PR #3](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/3) |
| Cerrar Caja del cajero (una vez por día, total recaudado por su unidad) | Empleado (cajero) | Juandome11 | [PR #5](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/5) |

Validaciones de carga implementadas por los integrantes:

- Período del festival válido (la fecha de fin no puede ser anterior a la de inicio). marioarcade / nahuelp22
- Rango de fechas del reporte válido (desde no posterior a hasta, y dentro del festival). nahuelp22
- La fecha del pedido debe ser la del día en que se carga. Richarttttt
- El pedido debe tener al menos un ítem, y los platos tienen que pertenecer a la misma unidad. Richarttttt
- DNI de 7 u 8 dígitos, solo números (empleados y responsables). _Juandome11, rama `CUValidacionesCargaDomenighetti`._
- Patente argentina válida (`AB123CD` o `ABC123`); se normaliza a mayúsculas y sin espacios ni guiones. _Juandome11._
- Un plato no puede repetir el nombre de otro de la misma unidad. _Juandome11._
- Dos unidades del mismo festival no pueden tener el mismo nombre comercial. _Juandome11._

## ApiRest (Hito 3)

API REST del sistema, documentada y probada con **Swagger**. Se desarrolla en la rama `api-rest`: cada integrante hace un controlador REST dentro de `controllers/api` con un endpoint **POST** y un endpoint **GET** (que filtra por al menos tres parámetros), y lo incorpora a `api-rest` con un Pull Request. Guía para armar un controlador: [docs/GUIA_API_REST.md](docs/GUIA_API_REST.md).

**Swagger:** con la aplicación levantada, abrir http://localhost:8080/swagger-ui/index.html (la definición en JSON está en `/v3/api-docs`).

**Autenticación:** todos los endpoints de `/api/**` usan **HTTP Basic** con los usuarios del sistema. En Swagger se toca **Authorize**, se ingresa usuario y contraseña, y a partir de ahí **Try it out** funciona en todos los endpoints.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Responsable | `resp.parrilla` | `resp123` |
| Empleado | `lucia.cocina@epicentro.test` | `emp123` |

**Errores:** todos los endpoints responden los errores en el mismo formato JSON (`status`, `error`, `mensaje`, `detalles`, `fecha`). 400 si falla una validación o una regla de negocio, 401 si falta autenticación, 403 si el usuario no tiene permiso.

### Controladores y endpoints por integrante

| Integrante | Controlador | Endpoint | Parámetros | PR |
|---|---|---|---|---|
| Juandome11 | `EmpleadoApiController` (`/api/empleados`) | `POST /api/empleados`: alta de un cocinero o cajero en la unidad del responsable | Cuerpo JSON: `tipo`, `rolCocina` o `turno`, `nombre`, `apellido`, `dni`, `email`, `fechaNacimiento`, `fechaIngreso` | [PR #7](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/7) |
| Juandome11 | | `GET /api/empleados`: empleados activos de la unidad | `texto` (nombre o apellido), `dni`, `tipo` (`COCINERO` o `CAJERO`); todos opcionales | [PR #7](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/7) |
| MarioArcade | `FestivalApiController` (`/api/festivales`) | `POST /api/festivales`: alta de un festival con sus costos (solo ADMIN) | Cuerpo JSON: `nombre`, `temporada`, `fechaInicio`, `fechaFin` y los costos `costoPorSuperficie`, `costoPorMontaje`, `plusElectricidad`, `sueldoBase`, `montoAnioAntiguedad`, `plusCocinero`, `plusCocineroAyudante`, `plusLavaplatos` | [PR #11](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/11) |
| MarioArcade | | `GET /api/festivales`: festivales filtrados, ordenados por fecha de inicio (cualquier usuario autenticado) | `nombre`, `temporada`, `desde`, `hasta` (yyyy-MM-dd); todos opcionales | [PR #11](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/11) |
| MarioArcade | `UnidadVentaApiController` (`/api/unidades-venta`) | `POST /api/unidades-venta`: registro de un Food Truck o Puesto Desarmable con su responsable y usuario (solo ADMIN) | Cuerpo JSON: `festivalId`, `tipo` (`FOOD_TRUCK` o `DESARMABLE`), `nombreComercial`, `superficie`, `codigo`, `patente` o `cantCarpas` y `tiempoMontaje`, y los datos del responsable (`nombre`, `apellido`, `dni`, `email`, `fechaNacimiento`, `username`, `password`) | [PR #12](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/12) |
| MarioArcade | | `GET /api/unidades-venta`: unidades filtradas, ordenadas por nombre comercial (cualquier usuario autenticado) | `nombre`, `codigo`, `festivalId`, `tipo`; todos opcionales | [PR #12](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/12) |
| nahuelp22 | `RentabilidadApiController` (`/api`) | `POST /api/platos`: alta de un plato en la unidad del responsable | Cuerpo JSON: `nombre`, `precioVenta`, `costoProduccion` | [PR #9](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/9) |
| nahuelp22 | | `GET /api/rentabilidad`: rentabilidad neta de las unidades de un festival (solo ADMIN) | `festivalId` (obligatorio), `unidad`, `desde`, `hasta` (opcionales) | [PR #9](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/9) |
| richarttttt | `PedidoRestController` (`/api/pedidos`) | `POST /api/pedidos`: alta de un pedido con sus ítems | Cuerpo JSON: `unidadId`, `fecha` (la del día), `detalles` (lista de `platoId` y `cantidad`) | [PR #10](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/10) |
| richarttttt | | `GET /api/pedidos`: pedidos filtrados con su total | `fecha` (yyyy-MM-dd), `festivalId`, `unidadId`; todos opcionales | [PR #10](https://github.com/Juandome11/TPGrupalOO2Hito2Grupo02/pull/10) |
