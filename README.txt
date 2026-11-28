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
* **Recurso nativo (Cámara + ML Kit):** Escaneo de código QR ficticio y respaldo de evidencia mediante `CameraX` y `ML Kit Barcode Scanning`.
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
   git clone [https://github.com/jeindey/GestionVentas.git](https://github.com/jeindey/GestionVentas.git)