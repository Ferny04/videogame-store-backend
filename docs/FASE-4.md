# Fase 4 definitiva · JWT, Swagger y validación final

La Fase 4 concentra el cierre previsto de las fases 4 y 5. La base de la implementación es el commit `308ff19ac7de249b20bc70fa711dfc00d6506844`. Sus 58 archivos se cotejaron con las huellas de GitHub y el ZIP de la Fase 3.

## Auditoría y referencia académica

Se revisaron el enunciado y las capturas de Teams, las guías previas, los ZIP de las fases 1 a 3 y el proyecto `market-backend-v2` disponible en la copia del curso. De la ADA 11 se revisaron los controladores, `Compra`, `CompraProducto`, `CompraProductoPK`, repositorios, mapeadores y tratamiento de errores. De la ADA 12 se revisaron `JwtUtil`, `JwtFilter`, `SecurityConfig`, `AuthController`, `AuthService`, `UsuarioCrudRepository`, `OpenApiConfig` y el SQL de usuarios.

| Hallazgo en la base | Decisión |
|---|---|
| `usuarios` ya tiene PK textual y columna `password_hash` de 60 caracteres con restricción BCrypt | Se reutilizan entidad, tabla y SQL. El aprovisionamiento inserta el hash desde una terminal local. |
| Basic Auth ya era provisional | Se elimina `CatalogSecurityConfig.java`. La misma protección JWT se aplica a `dev` y `pdn`. |
| La tienda ya dispone de veinte operaciones y ventas transaccionales | Se agrega documentación a los cuatro controladores y se conservan entidades, mapeadores, Cascade, contratos y cálculos. |
| Faltaban JWT, OpenAPI y protección frente a algunas coerciones de JSON | Se añaden las dependencias y el tratamiento estricto de tipos descrito abajo. |

### Comparación con el maestro

- Se conserva el patrón de la ADA 12 de emitir HS256, validar con `JwtUtil`, poblar el contexto con `JwtFilter`, consultar `UsuarioCrudRepository` en `AuthService` y verificar el hash con BCrypt. El login usa `username`, `password` y devuelve `token`.
- El esquema `bearerAuth` se declara en `VideogameStoreBackendApplication`, como pide Teams. `@SecurityRequirement` se declara en los cuatro controladores y el login es público. Los cuerpos documentados usan la anotación OpenAPI con nombre completo y MVC conserva su propio `@RequestBody`.
- Se usan Springdoc 3.2.0 y JJWT 0.12.6, las versiones de la referencia. `jjwt-api` se usa al compilar y `jjwt-impl` y `jjwt-gson` en ejecución. Gson serializa los claims de JJWT. Spring MVC conserva Jackson 3 para los JSON de la API. Se verificó la resolución y la ejecución en Spring Boot 4.1.3. [Notas oficiales de Springdoc](https://github.com/springdoc/springdoc-openapi/releases/tag/v3.2.0)
- Se permite únicamente POST del login y GET de la documentación sin autenticación. Las rutas de negocio están autenticadas y el resto se deniega. Se excluyeron de la cadena las excepciones para catálogos públicos que tenía el proyecto previo.
- La validación de Jackson rechaza fracciones en campos enteros, cadenas usadas como números o booleanos y números o booleanos usados en campos de texto. Los IDs numéricos de consola y videojuego deben ser positivos. Springdoc documenta los conflictos solamente en las operaciones anotadas para evitar añadir 409 a cada GET o al login. La arquitectura y los mapeos de ventas conservan el comportamiento anterior.

## Seguridad y estados

`POST /auth/login` busca la cuenta en PostgreSQL y comprueba BCrypt. Ante credenciales incorrectas, el cuerpo de la respuesta es vacío y se devuelve `401`. El servicio también ejecuta BCrypt cuando el usuario no existe. Así mantiene un flujo de verificación similar en ambos casos. La respuesta exitosa usa `Cache-Control: no-store` y contiene solo `token`.

JWT tiene emisor `videogame-store-backend`, asunto con el nombre de usuario y expiración de 30 minutos. La firma HS256 prueba que el token fue emitido con la clave válida y que su contenido no cambió. JWT no cifra el contenido. BCrypt genera hashes de contraseñas con sal y verifica la contraseña por comparación. La clave JWT se configura por entorno y la aplicación rechaza el arranque si falta o resulta inválida. La prueba de contexto crea una clave efímera propia para conservar el build.

`SecurityConfig` usa `STATELESS`, deshabilita Basic Auth, formulario, logout de sesión y CSRF para esta API sin sesión. En las operaciones de negocio, un JWT ausente, alterado o expirado deja la petición sin autenticación válida y produce `401` con `WWW-Authenticate: Bearer`. Todos los usuarios válidos comparten permisos de negocio. El `403` se produce si el usuario tiene JWT válido e intenta acceder a una ruta denegada, por ejemplo `GET /auth/login`, porque el login está expuesto solo por POST. Un error de autenticación conserva su `401`. La autorización no depende de un sistema de roles añadido para la demostración.

| Código | Caso representativo |
|---|---|
| 200 | Consulta, actualización o login exitoso |
| 201 | Consola, videojuego, cliente o venta creada |
| 204 | DELETE exitoso |
| 400 | Campos obligatorios ausentes, JSON inválido, tipos incompatibles o cantidad no válida |
| 401 | Login no aceptado o JWT ausente, inválido o vencido |
| 403 | Solicitante autenticado fuera de las rutas permitidas |
| 404 | Recurso inexistente. En ventas incluye un cliente o videojuego referenciado que no existe |
| 409 | Duplicidad, registro referenciado o restricción de integridad |
| 500 | Fallo inesperado. El entorno conserva el tratamiento de errores de Spring sin publicar trazas en la respuesta predeterminada |

## Integración segura en Windows

### 1. Verificar y copiar únicamente los cambios

Detén el backend anterior. Coloca el ZIP en Descargas o ajusta `$zip`. Ejecuta desde PowerShell:

```powershell
$ErrorActionPreference = 'Stop'
$repo = 'D:\videogame-store-backend'
$backup = 'D:\videogame-store-backend-RESPALDO-ANTES-FASE4'
$zip = Join-Path $env:USERPROFILE 'Downloads\videogame-store-backend-fase-4-final.zip'
$stage = Join-Path $env:TEMP ('videogame-fase4-' + [guid]::NewGuid().ToString('N'))
$base = '308ff19ac7de249b20bc70fa711dfc00d6506844'

Set-Location -LiteralPath $repo
$head = git rev-parse HEAD
if ($LASTEXITCODE -ne 0 -or $head -ne $base) { throw 'HEAD debe ser el tercer commit.' }
$pending = git status --porcelain
if ($LASTEXITCODE -ne 0 -or $pending) { throw 'Revisa primero los cambios locales.' }
if (-not (Test-Path -LiteralPath $zip -PathType Leaf)) { throw "Falta el ZIP en $zip" }
if (Test-Path -LiteralPath $backup) { throw "El respaldo ya existe en $backup" }

robocopy $repo $backup /E /XJ /R:1 /W:1
if ($LASTEXITCODE -ge 8) { throw "Falló el respaldo. Código $LASTEXITCODE." }

Expand-Archive -LiteralPath $zip -DestinationPath $stage
$source = Join-Path $stage 'videogame-store-backend'
$copy = @(
    'README.md',
    'build.gradle',
    'docs/FASE-4.md',
    'src/main/java/com/merida/tecnm/videogame_store_backend/VideogameStoreBackendApplication.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/AuthService.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/CatalogValidation.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/ConsoleService.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/VideogameService.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/persistence/crud/UsuarioCrudRepository.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/security/JwtFilter.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/security/JwtUtil.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/security/SecurityConfig.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/tools/CreateUser.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/config/JsonInputConfig.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/AuthController.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/ClientController.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/ConsoleController.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/SaleController.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/VideogameController.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/dto/LoginRequest.java',
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/dto/LoginResponse.java',
    'src/main/resources/application.properties',
    'src/test/java/com/merida/tecnm/videogame_store_backend/VideogameStoreBackendApplicationTests.java'
)
$remove = @(
    'src/main/java/com/merida/tecnm/videogame_store_backend/web/config/CatalogSecurityConfig.java'
)

foreach ($relative in $copy) {
    if (-not (Test-Path -LiteralPath (Join-Path $source $relative) -PathType Leaf)) {
        throw "Falta en el ZIP: $relative"
    }
}
foreach ($relative in $remove) {
    if (-not (Test-Path -LiteralPath (Join-Path $repo $relative) -PathType Leaf)) {
        throw "Falta en el repositorio: $relative"
    }
}
foreach ($relative in $copy) {
    $target = Join-Path $repo $relative
    New-Item -ItemType Directory -Path (Split-Path -Parent $target) -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $source $relative) -Destination $target -Force
}
foreach ($relative in $remove) {
    Remove-Item -LiteralPath (Join-Path $repo $relative)
}

git status --short --untracked-files=all
git diff --check
```

El respaldo queda en tu disco e incluye la carpeta Git y tus archivos locales. La copia enumera las rutas que se integran, deja tus perfiles privados en su sitio y retira solo la configuración Basic Auth obsoleta. Usa la base `videogame_store` de tu Fase 3 con tus datos actuales. No se requiere ejecutar SQL de instalación para esta integración.

### 2. Generar y cargar `JWT_SECRET`

En PowerShell, inicializa una vez el archivo cifrado con DPAPI. La misma cuenta de Windows puede volver a cargarlo después de reiniciar.

```powershell
$keyDir = Join-Path $env:LOCALAPPDATA 'VideogameStore'
$keyFile = Join-Path $keyDir 'jwt-secret.dpapi'
if (-not (Test-Path -LiteralPath $keyFile)) {
    New-Item -ItemType Directory -Path $keyDir -Force | Out-Null
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($bytes)
        $secret = ConvertTo-SecureString -String ([Convert]::ToBase64String($bytes)) -AsPlainText -Force
        try {
            $secret | ConvertFrom-SecureString | Set-Content -LiteralPath $keyFile -Encoding ASCII
        } finally {
            $secret.Dispose()
        }
    } finally {
        [Array]::Clear($bytes, 0, $bytes.Length)
        $rng.Dispose()
    }
}
```

En cada nueva terminal, incluidas las sesiones posteriores a un reinicio, ejecuta:

```powershell
$keyFile = Join-Path $env:LOCALAPPDATA 'VideogameStore\jwt-secret.dpapi'
$secret = ConvertTo-SecureString -String ((Get-Content -LiteralPath $keyFile -Raw).Trim())
try {
    $env:JWT_SECRET = [System.Net.NetworkCredential]::new('', $secret).Password
} finally {
    $secret.Dispose()
}
```

La variable se carga en la terminal actual. Mantén también disponibles las variables de PostgreSQL que ya usa tu perfil `dev`, si tu configuración privada las requiere.

### 3. Compilar, crear la cuenta y arrancar

```powershell
Set-Location -LiteralPath 'D:\videogame-store-backend'
java -version
.\gradlew.bat --version
.\gradlew.bat compileJava
if ($LASTEXITCODE -ne 0) { throw 'Falló compileJava.' }
.\gradlew.bat build
if ($LASTEXITCODE -ne 0) { throw 'Falló build.' }

java '-Dloader.main=com.merida.tecnm.videogame_store_backend.tools.CreateUser' `
  -cp 'build/libs/videogame-store-backend-0.0.1-SNAPSHOT.jar' `
  org.springframework.boot.loader.launch.PropertiesLauncher
if ($LASTEXITCODE -ne 0) { throw 'Revisa el resultado del aprovisionamiento.' }

.\gradlew.bat --no-daemon bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1 --server.port=8080'
```

El programa de alta solicita puerto, rol de PostgreSQL, nombre de usuario de la API, contraseña de API dos veces y contraseña del rol de PostgreSQL. Escribe las contraseñas cuando las pida la terminal. El rol necesita permiso de INSERT en `public.usuarios`. Ejecuta el paso de alta una sola vez por usuario. Si ya creaste la cuenta, pasa al arranque usando las credenciales elegidas en ese momento.

En IntelliJ abre **Run → Edit Configurations** y configura `VideogameStoreBackendApplication`. Selecciona JDK 25, usa `--spring.profiles.active=dev --server.address=127.0.0.1 --server.port=8080` en **Program arguments** y configura `JWT_SECRET` y las variables de PostgreSQL que necesite tu perfil en **Environment variables**. Conserva esa configuración local, con **Store as project file** desactivado. Si prefieres que IntelliJ herede la variable, cierra todas sus ventanas, carga la clave en PowerShell como arriba e inicia `idea64.exe` desde esa terminal con la ruta de tu instalación. Confirma en la consola de arranque que está activo el perfil `dev`. [Documentación de las configuraciones de IntelliJ](https://www.jetbrains.com/help/idea/run-debug-configuration.html)

## Guion para la demostración desde Swagger

Usa nombres de prueba nuevos, por ejemplo con el sufijo `F4-DEMO`. Los datos que quedaron de la Fase 3 sirven para GET y deben permanecer intactos.

1. Abre [Swagger UI](http://localhost:8080/swagger-ui.html). También están disponibles [index.html](http://localhost:8080/swagger-ui/index.html) y [OpenAPI JSON](http://localhost:8080/v3/api-docs). Despliega **Sales**, ejecuta GET `/sales` sin sesión y comprueba `401`.
2. En **Authentication**, abre POST `/auth/login`, elige **Try it out**, sustituye ambos marcadores y ejecuta. Espera `200`. Copia solo el valor de `token`, presiona **Authorize**, pega el JWT y cierra el diálogo. Repite GET `/sales` y espera `200`. Verifica también GET de los tres catálogos.
3. Crea una consola en POST `/consoles` y guarda el ID de la respuesta `201`. Crea tres videojuegos en POST `/videogames` con el ID real de esa consola y precios 799.90, 999.00 y 129.25. Crea un cliente con un ID nuevo en POST `/clients`. Comprueba `201` en cada alta.
4. En POST `/sales`, usa el cliente nuevo y los dos primeros juegos, con cantidades 2 y 1. Espera `201` y total 2598.80. Copia `saleId` para GET individual y pgAdmin.
5. Ejecuta PUT `/sales/{id}` con ese mismo cliente. Envía el primer juego con cantidad 3 y el tercer juego con cantidad 1. Espera `200`, mismo `saleId`, misma fecha y total 2528.95. Verifica en pgAdmin que se retiró el segundo videojuego y apareció el tercero.
6. Prueba un POST con cantidad 0 y otro con el mismo videojuego repetido. Espera `400`. Mientras exista la venta, intenta eliminar el cliente o uno de los videojuegos asociados y espera `409`. Envía un GET de venta por un ID inexistente y espera `404`.
7. Ejecuta DELETE `/sales/{id}` sobre la venta de prueba y espera `204`. GET de ese ID debe devolver `404`. En pgAdmin confirma que desaparecieron la cabecera y sus detalles y siguen existiendo el cliente y los videojuegos.
8. Para observar un `403` real del filtro, con el JWT válido puedes complementar la demostración desde otra terminal con una solicitud **GET** a `/auth/login`. Swagger ofrece solo el POST de inicio de sesión. El ejemplo usa un token leído de forma enmascarada:

```powershell
$maskedToken = Read-Host 'JWT vigente para comprobar la ruta denegada' -AsSecureString
try {
    $plainToken = [System.Net.NetworkCredential]::new('', $maskedToken).Password
    try {
        $response = Invoke-WebRequest -UseBasicParsing -Method GET -Uri 'http://127.0.0.1:8080/auth/login' -Headers @{Authorization = "Bearer $plainToken"}
    } catch {
        $response = $_.Exception.Response
        if ($null -eq $response) { throw }
    }
    if ([int]$response.StatusCode -ne 403) { throw "Se esperaba 403, se obtuvo $($response.StatusCode)" }
    Write-Host 'HTTP 403'
} finally {
    Remove-Variable plainToken -ErrorAction SilentlyContinue
    $maskedToken.Dispose()
}
```

### Consultas para pgAdmin

Sustituye `123` por el ID real que devolvió Swagger. Usa los mismos IDs antes y después de PUT y DELETE. Cambia `CLI-F4-DEMO` por el cliente creado y `201,202,203` por los tres IDs de videojuegos de prueba.

```sql
SELECT id_venta, id_cliente, fecha, medio_pago, comentario, estado
FROM public.ventas WHERE id_venta = 123;

SELECT id_venta, id_videojuego, cantidad, total, estado
FROM public.ventas_videojuegos WHERE id_venta = 123
ORDER BY id_videojuego;

SELECT count(*) AS detalles, COALESCE(sum(total), 0) AS importe_venta
FROM public.ventas_videojuegos WHERE id_venta = 123;

SELECT contype, pg_get_constraintdef(oid) AS definicion
FROM pg_constraint
WHERE conrelid = 'public.ventas_videojuegos'::regclass
  AND contype IN ('p', 'f');

SELECT id, nombre FROM public.clientes WHERE id = 'CLI-F4-DEMO';
SELECT id_videojuego, nombre, cantidad_stock FROM public.videojuegos
WHERE id_videojuego IN (201, 202, 203)
ORDER BY id_videojuego;

SELECT username, length(password_hash) AS longitud_hash
FROM public.usuarios
ORDER BY username;
```

La restricción compuesta evita que el mismo juego aparezca dos veces en la venta. La FK de los detalles hacia la venta carece de `ON DELETE CASCADE`. El borrado ocurre en Hibernate, que elimina los detalles antes que el maestro. Para comprobar que una venta inválida no se registró, usa un comentario único en la petición y consulta `SELECT id_venta FROM public.ventas WHERE comentario = 'F4-DEMO-RECHAZADA';`. Debe devolver cero filas.

## Resultados y matriz de cumplimiento

| Prueba ejecutada | Resultado observado |
|---|---|
| Compilación y build | `./gradlew --offline --no-daemon clean compileJava build` dio `BUILD SUCCESSFUL`. Se usó Temurin 25.0.5.1 en Linux, Gradle Wrapper 9.9.2, Spring Boot 4.1.3 y MapStruct 1.6.3. Se generaron los cinco mapeadores. Pasó la prueba original `contextLoads` con una clave efímera y sin `JWT_SECRET` en el entorno de Gradle. |
| Arranque y PostgreSQL | PostgreSQL 18.7 en base aislada `videogame_store`, puerto de pruebas 55486. El backend arrancó con `dev` y `pdn` con el SQL original y `ddl-auto=validate`. El proceso real rechazó un arranque sin `JWT_SECRET`. |
| Alta de cuenta | Se ejecutó `CreateUser` desde una terminal interactiva con credenciales efímeras. PostgreSQL guardó un hash de 60 caracteres. Repetir el alta rechazó el duplicado y conservó el hash anterior. |
| Autenticación y autorización | Login correcto y rechazo de credenciales incorrectas, usuario ausente, campos faltantes o mal tipados y JSON malformado. Se probó JWT válido, ausencia de JWT en los 20 endpoints, firma alterada, expiración, emisor incorrecto, ausencia de expiración, encabezados incorrectos y Basic Auth. Se observó 403 en `GET /auth/login` y acceso directo a `/error` con JWT válido. Las cuatro rutas base exigieron JWT también en `pdn`. |
| OpenAPI por HTTP | `/swagger-ui.html` redirigió a la interfaz. `/swagger-ui/index.html` y `/v3/api-docs` devolvieron 200. El documento contiene 21 operaciones, 12 parámetros de ruta documentados, 9 cuerpos con ejemplos explícitos y `bearerAuth` en los 20 CRUD. El POST y PUT de ventas incluyen detalles anidados. |
| Swagger en navegador | Chrome Headless Shell 158 abrió Swagger, mostró las 21 operaciones y ejecutó desde la interfaz GET sin JWT, login, Authorize, GET de los cuatro módulos, alta de consola, dos videojuegos, alta de cliente y POST/GET/PUT/DELETE de ventas. Se verificó el encabezado Bearer enviado por Swagger y la respuesta visible de cada operación. |
| Regresión con JWT | Pasaron 102 solicitudes de regresión de catálogos y 40 solicitudes del escenario de ventas. Se verificaron duplicados, referencias protegidas, datos inválidos, cantidades fraccionarias y desbordamientos. |
| SQL y atomicidad | PostgreSQL confirmó la cabecera y dos detalles, la PK compuesta, importes 1599.80 y 999.00, total 2598.80, retiro y alta de detalles en PUT y borrado del agregado. Se forzó un fallo de escritura del detalle con una restricción temporal en la base de pruebas. El POST dejó cero filas y el PUT conservó la venta anterior. El stock y los catálogos siguieron intactos. |

Las primeras ejecuciones de navegador requirieron instalar un ejecutable funcional y ajustar el control automatizado de la interfaz. La verificación completa se repitió con la versión definitiva del proyecto. La configuración DPAPI, los comandos de PowerShell, el botón Run de IntelliJ y la demostración con tus perfiles privados en Windows y PostgreSQL 18.6 quedan por ejecutar localmente.

El estado técnico describe las comprobaciones realizadas. Los puntos son los de la rúbrica y la calificación la asigna el maestro.

| Criterio oficial | Puntos | Requisito del maestro | Implementación y evidencia | Estado y comprobación local |
|---|---:|---|---|---|
| Configuración de Swagger | 10 | La interfaz despliega descripciones, códigos semánticos y el botón «Authorize» recibe correctamente el token. | Clase principal y cinco controladores. OpenAPI con 21 operaciones, parámetros y 9 ejemplos manuales. Chromium abrió Authorize y envió correctamente el JWT como Bearer. | Implementado y probado en el entorno aislado. Repetir en tu Windows con el JWT de tu cuenta. |
| Defensa de Seguridad | 10 | La API bloquea accesos no autorizados devolviendo 401/403 al intentar consumir cualquier endpoint protegido sin haber iniciado sesión. | `SecurityConfig`, `JwtFilter`, `JwtUtil`, `AuthService`, `AuthController` y `UsuarioCrudRepository`. Se comprobó el rechazo en las 20 operaciones sin JWT y una ruta excluida con JWT válido. | Implementado y probado. Mostrar el 401 en Swagger antes de autorizar. |
| Evaluación técnica en vivo | 20 | El código se ejecutará localmente y se realizarán pruebas HTTP reales (CRUD y transacciones) desde la interfaz gráfica /swagger-ui.html usando el token. | Cuatro controladores de negocio y el login. Se probaron las 20 operaciones mediante HTTP con JWT. En Swagger se creó el catálogo de prueba y se completó POST, GET, PUT y DELETE de una venta. | Implementado y probado en base aislada. Evaluación presencial pendiente. |
| Persistencia | 10 | Verificación en la base de datos de que la creación de tu registro «Maestro» persista automáticamente sus registros «Detalle» mediante Cascade. | `Venta`, `VentaVideojuego`, `VentaVideojuegoPK`, `VentaRepository` y `SaleService`. SQL confirmó dos detalles, altas y bajas en PUT, rollback y borrado del agregado. | Implementado y probado. Mostrar cabecera, detalle y PK en pgAdmin con IDs nuevos. |
| Manejo de Errores | 10 | Ausencia de errores HTTP 500 por mal manejo de datos primitivos o fallas de integridad referencial. | `JsonInputConfig`, validación de servicios y `ApiExceptionHandler`. Se verificaron valores mal tipados, fracciones, desbordamientos, duplicados, FK, referencias ausentes y errores de escritura. | Implementado y probado. Demostrar 400, 404 y 409 con datos de prueba. |
| **Total** | **60** | | | |

**Filtro obligatorio del repositorio.** Verificados los tres commits publicados en inglés de los días 25, 26 y 27 de noviembre en hora local de Mérida. El cuarto commit, el push y el enlace en Teams corresponden a tu entrega. Usa `git log -4` para verificar los mensajes y días después de publicar.

## Inventario exacto

### Agregados

- `README.md`
- `docs/FASE-4.md`
- `src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/AuthService.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/persistence/crud/UsuarioCrudRepository.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/security/JwtFilter.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/security/JwtUtil.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/security/SecurityConfig.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/tools/CreateUser.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/config/JsonInputConfig.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/AuthController.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/dto/LoginRequest.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/dto/LoginResponse.java`

### Modificados

- `build.gradle`
- `src/main/java/com/merida/tecnm/videogame_store_backend/VideogameStoreBackendApplication.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/CatalogValidation.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/ConsoleService.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/domain/service/VideogameService.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/ClientController.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/ConsoleController.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/SaleController.java`
- `src/main/java/com/merida/tecnm/videogame_store_backend/web/controller/VideogameController.java`
- `src/main/resources/application.properties`
- `src/test/java/com/merida/tecnm/videogame_store_backend/VideogameStoreBackendApplicationTests.java`

### Eliminados

- `src/main/java/com/merida/tecnm/videogame_store_backend/web/config/CatalogSecurityConfig.java`

Los controladores preexistentes recibieron documentación OpenAPI. La validación de IDs se añadió a los servicios de consolas y videojuegos y se reforzó el parser de JSON. `build.gradle` resuelve JJWT y Springdoc. La clase principal declara el esquema requerido. La prueba original `contextLoads` usa una clave efímera. Las guías de Fases 2 y 3 se conservan como registro histórico y sus instrucciones de autenticación temporal ya fueron sustituidas por las de esta guía.

## Auditoría y cuarto commit

Se cotejaron las huellas de los 21, 46 y 58 archivos de los tres commits publicados con sus ZIP respectivos, se inspeccionaron archivos nuevos y modificados y se revisaron los perfiles de ejemplo, el SQL y la configuración. `.gitignore` sigue excluyendo perfiles privados, archivos `.env` y metadatos locales de IntelliJ. El ZIP contiene el wrapper y excluye datos de prueba, cachés, compilados, bases de datos, credenciales y archivos privados. El código de aprovisionamiento requiere entrada interactiva. La prueba de contexto genera la clave y los ensayos HTTP y de navegador usaron credenciales efímeras fuera del proyecto. Una búsqueda de patrones es una comprobación complementaria a revisar el diff completo.

En la primera terminal, detén el backend y reutiliza `$copy` y `$remove` del bloque de integración:

```powershell
Set-Location -LiteralPath 'D:\videogame-store-backend'
git status --short --untracked-files=all
$private = @('src/main/resources/application-dev.properties',
             'src/main/resources/application-pdn.properties', '.env', '.env.local')
foreach ($path in $private) {
    git check-ignore -q -- $path
    if ($LASTEXITCODE -ne 0) { throw "Git no ignora $path" }
}
if (git diff --cached --name-only) { throw 'Revisa la preparación de cambios previa.' }

git add -- @copy
if ($LASTEXITCODE -ne 0) { throw 'Falló git add.' }
git add -u -- @remove
if ($LASTEXITCODE -ne 0) { throw 'Falló preparar la eliminación.' }

$staged = @(git -c core.quotepath=false diff --cached --name-only)
$expected = @($copy + $remove)
if (Compare-Object ($expected | Sort-Object) ($staged | Sort-Object)) {
    throw 'El área de preparación no coincide con el inventario.'
}
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Revisa los errores del diff.' }
git diff --cached --stat
git grep --cached -IlE 'BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY|eyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+|\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}' -- .
git --no-pager diff --cached
```

Una búsqueda de Git sin coincidencias devuelve código 1. Si aparecen rutas, inspecciónalas localmente sin compartir valores. Revisa los perfiles ignorados y que el diff preparado contenga solo lo esperado. Cuando concluyas tus pruebas:

```powershell
git commit -m 'feat: implement JWT security, Swagger documentation and finalize API'
git log -4 --format='%h %ad %s' --date=local
```
