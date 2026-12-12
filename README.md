# GestiónVentas — Gestión móvil del registro y validación de ventas

## 1. Nombre del proyecto
**GestiónVentas** (`com.casosemestral.gestionventas`) — Aplicación móvil Android desarrollada en **Kotlin** y **Jetpack Compose** bajo arquitectura **MVVM**, basada en el caso *Gestión móvil del registro y validación de ventas* (asignatura **DSY1105 — Desarrollo de Aplicaciones Móviles**, Duoc UC). Todos los datos, usuarios, clientes, códigos, montos, comprobantes y credenciales/llaves son estrictamente ficticios con fines académicos.

## 2. Integrantes
* **Francisca Espina** — Uso de cámara/QR, validaciones, `VentaCard` y componentes de interfaz.
* **Jean Paul Indey** — Estructura del proyecto, persistencia con Room (`AppDatabase`, `VentaDao`, `VentaEntity`), `VentaRepository`, `VentaUiState`, `VentaViewModel`, capa remota (`Retrofit`) y lógica de registro/edición.
* **Docente:** Vicente Zapata | **Sección:** 004V

## 3. Funcionalidades
* **Navegación y control de flujo:** Flujo con `Navigation Compose` (`LoginScreen` → `MenuScreen` → `ListaVentasScreen` → `VentaFormScreen`, incluyendo `QrScannerScreen`, selección/control por rol `RolUsuario` y cierre de sesión con limpieza de pila).
* **Gestión de ventas (CRUD y estados):**
  * Registro y edición de ventas con tipo de convenio/servicio, fecha de operación, cliente ficticio, monto, código de autorización y observaciones.
  * Listado reactivo con `StateFlow` y `UiState`, búsqueda por código de autorización, edición restringida cuando la operación no está validada y eliminación.
  * Cambio de estado/trazabilidad (`Borrador`, `Pendiente de revisión`, validación/observación) y persistencia local con **Room** (`ventas_db`) mediante **KSP**.
* **Validaciones de negocio:** Campos obligatorios, formato de fecha, monto numérico mayor a `0` y prevención de códigos de autorización duplicados.
* **Recurso nativo 1 (Cámara + ML Kit):** Escaneo de código QR ficticio y respaldo de evidencia mediante `CameraX` y `ML Kit Barcode Scanning` (permiso `CAMERA` solicitado en tiempo de ejecución).
* **Recurso nativo 2 (Galería / Photo Picker):** Adjuntar la foto de la boleta o vale como comprobante (`PickVisualMedia`), con vista previa animada y bordes redondeados (`ComprobantePreview`). No requiere permiso de almacenamiento.
* **Indicadores económicos externos:** Visualización de indicadores públicos (`IndicadoresCard`, `IndicadoresViewModel`, `IndicadoresRepository`) sin interferir en los datos de ventas ni en la base local.
* **Pruebas unitarias y firma:** Suite de pruebas unitarias configurada con **JUnit**, **MockK**, **Coroutines Test** y **Turbine**, y configuración de firma `release` en `app/build.gradle.kts`.

## 4. Endpoints utilizados (API externa y microservicio)
* **API externa pública (`mindicador.cl`):**
  * **Base URL:** `https://mindicador.cl/`
  * **Endpoint (`MindicadorApiService`):** `GET api` (`getIndicadores()`) — Consulta los indicadores económicos (`MindicadorResponseDto`) para mostrarlos en la interfaz.
* **Microservicio propio en Spring Boot (`VentaApiService`):**
  * **Base URL (emulador Android):** `http://10.0.2.2:8080/` (apunta al `localhost:8080` del equipo host; configurada en `RetrofitClient` con `OkHttpClient`, `HttpLoggingInterceptor` en nivel `BODY` y *timeouts* de 10 segundos).
  * **Endpoints:**
    * `GET api/ventas` (`obtenerVentas()`) — Obtiene el listado de ventas (`Response<List<VentaApiDto>>`).
    * `GET api/ventas/{id}` (`obtenerVentaPorId(id)`) — Consulta una venta por su `id`.
    * `POST api/ventas` (`crearVenta(venta)`) — Registra una nueva venta (`VentaApiDto`).
    * `PUT api/ventas/{id}` (`actualizarVenta(id, venta)`) — Actualiza una venta existente.
    * `DELETE api/ventas/{id}` (`eliminarVenta(id)`) — Elimina una venta por `id`.
    * `PATCH api/ventas/{id}/estado` (`cambiarEstado(id, request)`) — Actualiza el estado de la venta mediante `CambioEstadoDto`.

## 5. Pasos para ejecutar
1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/jeindey/GestionVentas.git   ```
2. **Levantar el microservicio** (`ventas-api`, JDK 17+): abrir la carpeta en IntelliJ/VS Code y ejecutar `VentasApiApplication`, o `mvn spring-boot:run`. Queda en `http://localhost:8080`.
3. **Abrir `GestionVentas` en Android Studio**, esperar la sincronización de Gradle y ejecutar en un emulador (el emulador ve el microservicio en `http://10.0.2.2:8080/`; el tráfico HTTP local está habilitado con `android:usesCleartextTraffic="true"` en el `AndroidManifest.xml`).
4. **Usuarios de prueba (ficticios):** `vendedor1 / ven123`, `vendedor2 / ven456`, `supervisor / super123`, `validador / val123`, `admin / admin123`, `auditor / audi123`.

## 5.1 Roles y privilegios
| Rol | Privilegios |
|---|---|
| Vendedor | Registra, edita, elimina (si es editable) y envía ventas a revisión |
| Supervisor / Encargado de digitación | Revisa, valida, observa y rechaza ventas |
| Administrador | Valida ventas y administra usuarios (cambia roles y elimina cuentas) |
| Auditor | Consulta y filtra ventas en modo solo lectura |

## 5.2 Gestión de usuarios
* **Registro:** crea cuentas nuevas con rol Vendedor (validación de nombre, usuario, correo y clave).
* **Recuperación de contraseña:** con usuario + correo registrado se define una nueva clave.
* **Modificación de perfil:** cambio de nombre, correo y clave (exige la clave actual).
* Los usuarios se guardan en Room (tabla `usuarios`, migración 1→2 sin pérdida de ventas) y las claves se almacenan encriptadas con SHA-256.

## 6. Pruebas unitarias
Ubicadas en `app/src/test/java/com/casosemestral/gestionventas/`, separadas por responsabilidad:

| Archivo | Qué prueba |
|---|---|
| `ui/venta/BaseVentaViewModelTest` | Clase base (configuración común con MockK) que heredan las pruebas del `VentaViewModel` |
| `ui/venta/VentaValidacionFormularioTest` | Validaciones del formulario |
| `ui/venta/VentaGuardadoTest` | Guardar, enviar a revisión, editar y código duplicado |
| `ui/venta/VentaSupervisorTest` | Validar, rechazar y observar ventas |
| `ui/venta/VentaEliminacionTest` | Eliminación de ventas |
| `ui/venta/VentaSincronizacionTest` | Sincronización con el microservicio |
| `ui/venta/VentaListaFiltrosTest` | Lista reactiva, búsqueda, filtros y rol |
| `ui/venta/VentaRecursosNativosTest` | Lógica del QR (cámara) y del comprobante (galería) |
| `ui/venta/VentaUiStateTest` / `EstadoVentaTest` | Filtrado de la lista y regla de estados editables |
| `ui/login/LoginViewModelTest` | Inicio de sesión |
| `ui/login/RolUsuarioTest` | Privilegios de los 4 roles |
| `ui/registro/RegistroViewModelTest` | Registro de usuarios |
| `ui/recuperar/RecuperarClaveViewModelTest` | Recuperación de contraseña |
| `ui/perfil/PerfilViewModelTest` | Modificación de perfil |
| `ui/admin/AdminUsuariosViewModelTest` | Administración de usuarios |
| `utils/UsuarioValidadorTest` | Reglas de validación de usuario |
| `data/repository/UsuarioRepositoryTest` | Repositorio de usuarios (Room) |
| `ui/indicadores/IndicadoresViewModelTest` | ViewModel de la API externa |
| `data/repository/VentaRepositoryLocalTest` | Persistencia local en Room (modo offline) |
| `data/repository/VentaRepositoryRemotoTest` | Comunicación con el microservicio (Retrofit) |
| `data/repository/IndicadoresRepositoryTest` | Repositorio de la API externa |
| `data/remote/VentaMapperTest` | Conversión `VentaEntity` ↔ `VentaApiDto` |

* Ejecutar todas: clic derecho en la carpeta `test` → **Run 'Tests in ...'**, o `./gradlew testDebugUnitTest`.
* Reporte de cobertura: `./gradlew createDebugUnitTestCoverageReport` → `app/build/reports/coverage/test/debug/index.html`.

## 7. APK firmado
* **Keystore:** `gestionventas_key.jks` en la raíz del proyecto (alias `gestionventas_alias`). La configuración de firma está en `signingConfigs` de `app/build.gradle.kts`.
* **Generar:** Android Studio → *Build* → *Generate Signed App Bundle / APK* → *APK* → seleccionar `gestionventas_key.jks` → variante `release`. También: `./gradlew assembleRelease`.
* **Ubicación del APK:** `app/release/app-release.apk` (o `app/build/outputs/apk/release/app-release.apk`).
* Las claves son ficticias y solo de uso académico.
