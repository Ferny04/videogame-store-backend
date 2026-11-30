# Videogame Store Backend

API REST de una tienda de videojuegos para el proyecto final de Desarrollo Backend de Ingeniería en Sistemas Computacionales del Instituto Tecnológico de Mérida. Integra catálogos, ventas Maestro-Detalle, autenticación JWT y documentación interactiva.

| Tecnología | Versión del proyecto |
|---|---|
| Java | 25, con Temurin 25.0.4.1 como entorno local |
| Spring Boot | 4.1.3 |
| Gradle Wrapper | 9.9.2 |
| MapStruct | 1.6.3 |
| PostgreSQL | 18 |
| JJWT | 0.12.6 |
| Springdoc OpenAPI | 3.2.0 |

## Arquitectura

`web.controller` recibe peticiones y devuelve `ResponseEntity`. `domain.service` aplica validaciones, cálculos y transacciones. `domain.repository` define el contrato que implementa `persistence` con Spring Data en `persistence.crud`. Las entidades están en `persistence.entity` y la conversión al dominio se genera en `persistence.mapper` con MapStruct. `security` contiene la cadena de filtros, la emisión y la validación de JWT. `web.dto` contiene el contrato de login. `tools` incluye el aprovisionamiento local de usuarios.

PostgreSQL usa seis tablas. Una consola tiene videojuegos. Un cliente tiene ventas. `ventas_videojuegos` usa la PK compuesta `(id_venta, id_videojuego)`. JPA propaga el guardado y borrado de `Venta` a sus detalles con Cascade y elimina los detalles retirados con `orphanRemoval`. `usuarios` guarda el nombre de usuario y un hash BCrypt.

## Configuración local

1. Selecciona JDK 25 para el proyecto y para Gradle en IntelliJ. Desde PowerShell, comprueba con `java -version` y `.\gradlew.bat --version`.
2. Usa PostgreSQL en el puerto 5432 y la base `videogame_store`. Para una instalación nueva, crea la base y ejecuta `docs/videogame-store.sql` dentro de ella una vez. Si ya tienes el esquema creado, usa la base existente. La aplicación utiliza `ddl-auto=validate`.
3. Conserva tus perfiles locales `src/main/resources/application-dev.properties` y `application-pdn.properties`. Para una instalación nueva, toma los ejemplos de `docs`. El ejemplo `dev` usa `DB_USER`, `DB_PASSWORD` y opcionalmente `DB_PORT`. El ejemplo `pdn` usa además `DB_HOST` y `DB_NAME`. Si tu perfil privado configura los valores directamente, la aplicación lee ese perfil.
4. Genera `JWT_SECRET` con un generador criptográfico y codifica al menos 32 bytes aleatorios en Base64. Configura esta clave como variable de entorno JWT_SECRET en PowerShell o en la configuración local de ejecución de IntelliJ IDEA. No publiques su valor en el repositorio.

### Compilar, crear el primer usuario y arrancar

Con PostgreSQL iniciado y el perfil privado configurado, ejecuta desde la raíz:

```powershell
.\gradlew.bat clean build
if ($LASTEXITCODE -ne 0) { throw 'Build fallido.' }

java '-Dloader.main=com.merida.tecnm.videogame_store_backend.tools.CreateUser' `
  -cp 'build/libs/videogame-store-backend-0.0.1-SNAPSHOT.jar' `
  org.springframework.boot.loader.launch.PropertiesLauncher

.\gradlew.bat --no-daemon bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1 --server.port=8080'
```

Ejecuta el aprovisionamiento una vez por cuenta desde una terminal interactiva. Te pide el rol de PostgreSQL, el nombre del usuario de API y las contraseñas de forma enmascarada. Inserta únicamente el hash en PostgreSQL. La contraseña de API y la contraseña del rol de PostgreSQL son independientes. El arranque por `bootRun` necesita `JWT_SECRET` en el entorno. En IntelliJ ejecuta `VideogameStoreBackendApplication` con el perfil `dev` y la misma configuración local.

## Autenticación y Swagger

Abre [Swagger UI](http://localhost:8080/swagger-ui.html). Ejecuta `POST /auth/login` con los datos ingresados al crear el usuario y copia el valor de `token`. En **Authorize**, pega el JWT solo. Swagger añade el prefijo `Bearer`. El JWT dura 30 minutos. Si expira, vuelve a iniciar sesión y autoriza el nuevo token. Una petición protegida sin un JWT válido devuelve `401`. Una ruta excluida por la política, con un JWT válido, devuelve `403`.

| Módulo | Rutas | Operaciones |
|---|---|---|
| Consolas | `/consoles`, `/consoles/{id}` | GET lista y detalle, POST, PUT, DELETE |
| Videojuegos | `/videogames`, `/videogames/{id}` | GET lista y detalle, POST, PUT, DELETE |
| Clientes | `/clients`, `/clients/{id}` | GET lista y detalle, POST, PUT, DELETE |
| Ventas | `/sales`, `/sales/{id}` | GET lista y detalle, POST, PUT, DELETE |
| Login | `/auth/login` | POST |

### Venta Maestro-Detalle

Ejemplo para `POST /sales`. Sustituye los IDs por los que devuelva tu catálogo.

```json
{
  "clientId": "CLI-F3-001",
  "paymentMethod": "E",
  "comment": "Venta de ejemplo",
  "items": [
    {"videogameId": 2, "quantity": 2},
    {"videogameId": 3, "quantity": 1}
  ]
}
```

El servidor calcula los importes con `BigDecimal`. Usa el ID de la respuesta para GET, PUT y DELETE. PUT recibe la lista completa de detalles, conserva la fecha original y recalcula los importes. Verifica la persistencia y eliminación de los registros en las tablas ventas y ventas_videojuegos mediante pgAdmin.

Mantén fuera del repositorio los archivos de perfiles privados, los tokens y los secretos. Usa el backend local en loopback para la evaluación. Para un despliegue real, protege el transporte con HTTPS y conserva la clave fuera del código fuente.
