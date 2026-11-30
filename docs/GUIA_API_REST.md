# Guía para armar tu controlador REST (Hito 3)

Cada integrante hace **un controlador REST** con un **POST** y un **GET que filtre por al menos 3 parámetros**, documentados en Swagger. La base (Swagger, seguridad y manejo de errores) ya está en la rama `api-rest`.

## 1. Rama y Pull Request

```bash
git checkout api-rest
git pull
git checkout -b ApiRest<Funcionalidad><Apellido>      # por ejemplo ApiRestFestivalesRibe
```

- Al terminar, abrí el Pull Request **con base `api-rest`** (no `main`). En GitHub se elige en "base".
- En la descripción del PR contá lo que hiciste: controlador, DTOs, consultas nuevas, tests.
- Cuando tengas el link del PR, completá tu fila en la sección **ApiRest** del README.

## 2. Qué archivos creás

| Qué | Dónde |
|---|---|
| El controlador | `controllers/api/<Nombre>ApiController.java` |
| DTOs de entrada y salida | `dtos/api/` (por ejemplo `FestivalRequestDTO`, `FestivalResponseDTO`) |
| Consulta nueva del GET, si hace falta | en el repositorio que corresponda (`repositories/`) |
| Tests | `src/test/java/com/unla/epicentrogourmet/` |

## 3. Reglas

- **Reutilizá los servicios que ya existen** (`FestivalService`, `StaffService`, `PedidoService`...). La lógica de negocio no se copia al controlador.
- **Nunca devuelvas una entidad** (`Festival`, `Staff`...): usá un DTO de salida. Las entidades tienen relaciones lazy y rompen el JSON.
- **POST:** recibe el cuerpo con `@Valid @RequestBody`, y responde **201** con el recurso creado.
- **GET:** los filtros son `@RequestParam(required = false)`, al menos tres, y se combinan. Sin filtros devuelve todo.
- **Errores:** lanzá `NegocioException` (400) o `new ResponseStatusException(HttpStatus.NOT_FOUND, "mensaje")`. El manejador de la API los convierte a JSON.
- **Permisos:** todo `/api/**` ya exige estar autenticado. Si tu endpoint es de un rol, agregá `@PreAuthorize("hasRole('ADMIN')")` (o `RESPONSABLE`, `EMPLEADO`).
- **Swagger:** poné `@Tag` en el controlador, `@Operation` en cada endpoint, `@Parameter` en los filtros y `@Schema(example = "...")` en los campos de los DTOs, así el cuerpo viene precargado y la defensa sale rápida.
- Las fechas van como `yyyy-MM-dd`.

## 4. Esqueleto de un controlador

Es un ejemplo con festivales; cambialo por tu tema.

```java
@RestController
@RequestMapping("/api/festivales")
@Tag(name = "Festivales", description = "Alta y consulta de festivales")
public class FestivalApiController {

    private final IFestivalService festivalService;

    public FestivalApiController(IFestivalService festivalService) {
        this.festivalService = festivalService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un festival", description = "Da de alta un festival con sus costos.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Festival creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(schema = @Schema(implementation = ApiErrorDTO.class)))
    })
    public ResponseEntity<FestivalResponseDTO> crear(@Valid @RequestBody FestivalRequestDTO dto) {
        Festival creado = festivalService.crear(dto.aFestivalAltaDTO());
        return ResponseEntity.created(URI.create("/api/festivales/" + creado.getId()))
                .body(FestivalResponseDTO.de(creado));
    }

    @GetMapping
    @Operation(summary = "Buscar festivales", description = "Todos los filtros son opcionales y se combinan.")
    public List<FestivalResponseDTO> buscar(
            @Parameter(description = "Parte del nombre", example = "Primavera")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Temporada", example = "Verano")
            @RequestParam(required = false) String temporada,
            @Parameter(description = "Festivales que terminan desde esta fecha (yyyy-MM-dd)", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde) {
        return festivalService.buscar(nombre, temporada, desde).stream().map(FestivalResponseDTO::de).toList();
    }
}
```

Imports de Swagger: `io.swagger.v3.oas.annotations.Operation`, `Parameter`, `tags.Tag`, `responses.ApiResponse`, `responses.ApiResponses`, `media.Content`, `media.Schema`.

## 5. Cómo probarlo

1. Levantá la app (variables de entorno definidas, base cargada con `scripts/datos_prueba.sql`).
2. Abrí http://localhost:8080/swagger-ui/index.html.
3. Tocá **Authorize** e ingresá un usuario (por ejemplo `admin` / `admin123`).
4. Abrí tu endpoint, **Try it out**, **Execute**.
5. Escribí tests con `MockMvc` y `httpBasic("admin", "admin123")`; mirá `ApiInfraestructuraTest` como ejemplo.

## 6. Antes de abrir el PR

- `.\mvnw.cmd test` pasa (con las variables de entorno definidas).
- Tu POST y tu GET se prueban bien desde Swagger.
- No tocaste `application.yml`, `pom.xml` ni la seguridad. Si hace falta, avisá al grupo.
- Tenés a mano para la defensa: el cuerpo del POST y los valores de los filtros del GET.
