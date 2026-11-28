# Gestión de Ventas — Aplicación Móvil Android

## 1. Descripción del Proyecto y Contexto
Aplicación móvil Android desarrollada en Kotlin bajo arquitectura **MVVM** (`Model - View - ViewModel`) para el registro, gestión, revisión y control de estados de ventas (`Borrador`, `Pendiente de revisión`, `Validada`, `Observada`, `Rechazada`), integrando almacenamiento local con **Room**, sincronización con un microservicio propio vía **Retrofit** y consulta de indicadores económicos externos. Todos los datos y llaves utilizados son ficticios con fines académicos.

## 2. Arquitectura y Organización de Paquetes
El código se organiza separando responsabilidades en capas:
- `ui/`: pantallas Compose, estados de UI (`UiState`), roles (`RolUsuario`) y `ViewModel` (`VentaViewModel`).
- `data/local/`: persistencia con Room, entidades (`VentaEntity`) y DAOs (`VentaDao`).
- `data/remote/`: cliente de red, DTOs (`VentaApiDto`) y repositorios (`VentaRepository`).
- `utils/` / `util/`: utilidades auxiliares y reglas de apoyo para pruebas unitarias.

## 3. Integración con Microservicio y API Externa
- **Microservicio propio:** expone y sincroniza los datos y cambios de estado de las ventas desde `VentaRepository`, complementando la persistencia local en Room.
- **API externa:** consulta información externa independiente del dominio interno de ventas (como indicadores económicos), desacoplada de las reglas de negocio del microservicio.

## 4. Pruebas Unitarias y Cobertura
- Se implementaron pruebas unitarias locales (`src/test/java`) con **JUnit**, **MockK** y **Kotlin Coroutines Test** sobre validaciones de formulario, estados de venta, flujo QR y operaciones de repositorio/ViewModel.
- En la ejecución con cobertura se obtuvieron **30 pruebas unitarias aprobadas**, alcanzando un **85% de cobertura de líneas en `data.repository`**.

## 5. Firma Digital y Generación de APK `release`
El APK firmado en variante `release` (`app-release.apk`) se generó mediante **Build > Generate Signed App Bundle / APK...** utilizando el keystore **`gestionventas_key.jks`** (`key0`).

![Evidencia de gestionventas_key.jks y APK firmado](docs/evidencia_firma_apk.png)

## 6. Instrucciones de Ejecución, Repositorio y Gestión
1. Abrir el proyecto en **Android Studio** y esperar la sincronización de Gradle.
2. Levantar el microservicio backend correspondiente y verificar la configuración de red.
3. Ejecutar la app en emulador o dispositivo Android, o correr las pruebas unitarias desde el IDE.
4. **Repositorio GitHub:** https://github.com/jeindey/GestionVentas
5. **Tablero Trello:** https://trello.com/b/cTjZleSy/gestion-venta
6. **Integrantes del equipo:** Francisca Espina, Jean Indey