# SISE Pro API: ejecución local y despliegue en la nube

## Versión 1.3.0: autenticación con JWT (actividad GA11-220501098-AA3)

- `POST /auth/login` devuelve `token`, `tipo` (Bearer) y `expiraEnMinutos` (480).
- Todos los servicios `/aprendiz/*` exigen el encabezado `Authorization: Bearer <token>`; sin él, o con un token vencido o alterado, responden **401**.
- La app 1.3.0 guarda el token y lo envía en cada petición.
- Proceso de desarrollo ajustado: ver `docs/PROCESO.md`.

## Versión 1.2.0: correcciones de calidad (evidencia GA11-220501098-AA1-EV02)

| Defecto | Corrección |
|---|---|
| D01 Contraseñas en texto plano | Se cifran con BCrypt (`WebConfig`, `AuthServicesImpl`). Las contraseñas antiguas se cifran solas en el siguiente inicio de sesión. |
| D02 Usuario y clave de la BD en el código | Se leen de variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). En el PC van en `config/local.properties`, que git ignora. |
| D03 CORS abierto a cualquier origen | Solo se aceptan los orígenes de `CORS_ALLOWED_ORIGINS` (`WebConfig`). |
| D04 HTTP sin cifrar | En la nube la API se publica por HTTPS y la app release solo permite HTTPS. |
| D05 `ddl-auto=update` | El esquema lo crea `schema.sql`, que está versionado, y Hibernate solo lo valida (`ddl-auto=validate`). |
| D06 Registro duplicado no atómico (error 500) | Restricción UNIQUE más captura de `DataIntegrityViolationException`, con respuesta 409. |
| D07 `modifyAprendiz` devolvía null | Ahora devuelve `Optional<Aprendiz>`. |
| D08 `show-sql=true` | Queda desactivado por defecto (`SHOW_SQL`). |
| D09 Mensajes sin tildes | Los mensajes de la API y de las validaciones llevan tildes. |
| D10 URL fija en la app | La URL se define por tipo de compilación en `build.gradle` y `gradle.properties`. |

Otras mejoras: se agregó el servicio `GET /health` y 13 pruebas automáticas nuevas (`AuthServicesImplTest`, `ApiIntegrationTest`). Las pruebas usan una base de datos H2 en memoria.

## Ejecutar en el PC (NetBeans)

1. Crea el archivo `config/local.properties` (no se sube a GitHub):
   ```properties
   DB_URL=jdbc:mysql://localhost:3306/prueba
   DB_USERNAME=root
   DB_PASSWORD=tu_clave_local
   SHOW_SQL=true
   ```
2. Ejecuta el proyecto como siempre. La API queda en `http://localhost:8080`.
3. Pruebas automáticas: `mvn test`.

## Despliegue en la nube

```
App Android (APK release) --HTTPS--> Render (Docker, Spring Boot) --TLS--> TiDB Cloud Starter (MySQL compatible)
```

### 1. Base de datos: TiDB Cloud Starter (gratis)
1. Crea una cuenta en https://tidbcloud.com y luego una instancia **Starter**.
2. En **Connect**, elige el conector *Java / JDBC* y genera la contraseña.
3. En el **SQL Editor**, ejecuta `CREATE DATABASE sisepro;`. Las tablas las crea la API la primera vez que arranca.
4. Anota el host (`gateway01....tidbcloud.com`), el puerto (4000), el usuario (`xxxx.root`) y la contraseña.

### 2. API: Render (gratis)
1. Crea una cuenta en https://render.com con tu usuario de GitHub.
2. Elige **New > Web Service**, selecciona el repositorio `Programa-Git`, en Runtime pon **Docker** y en Plan **Free**.
3. Agrega estas variables de entorno:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:4000/sisepro?sslMode=VERIFY_IDENTITY` |
| `DB_USERNAME` | usuario de TiDB |
| `DB_PASSWORD` | contraseña de TiDB |
| `CORS_ALLOWED_ORIGINS` | `https://sisepro952.dpdns.org` |
| `JWT_SECRET` | clave aleatoria de 32 caracteres o más (ver abajo) |

4. En **Health Check Path** escribe `/health`.

> **JWT_SECRET** firma los tokens de inicio de sesión (versión 1.3.0). Para generarla en PowerShell:
> `$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)`
> Si no se define, la API usa una clave temporal y los usuarios deben volver a iniciar sesión cada vez que el servidor se reinicia.
5. Render compila el `Dockerfile`, corre las pruebas y publica la API en `https://NOMBRE.onrender.com`.

> El plan gratuito de Render "duerme" el servicio después de 15 minutos sin uso. La primera petición después de eso tarda cerca de un minuto, y por eso la app espera hasta 60 segundos.

### 3. App Android
1. En `sise-mobile/gradle.properties`, pon la URL de Render en `SISE_API_URL`. Debe terminar en `/`.
2. En Android Studio, ve a **Build > Generate Signed App Bundle / APK > APK** y elige la variante **release**.
3. Instala el APK en el celular. La app usará la API en la nube por HTTPS.
