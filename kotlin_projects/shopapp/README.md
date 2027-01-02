# ShopApp

**Autor:** Antoni Xavier Fernández Chasi  
**Asignatura:** Programación IV · Universidad UTE

Aplicación Android nativa de comercio electrónico. Los clientes exploran el catálogo, compran y siguen sus pedidos; las cuentas staff administran categorías, productos, pedidos y usuarios. Consume la API REST ShopAPI con autenticación JWT.

Desarrollada siguiendo el tutorial [Shop App Kotlin](https://francisco-higuera.site/tutorials/shop-app-kotlin).

## Funciones

- **Cuenta:** registro, inicio de sesión, renovación automática del token, recuperación de contraseña y avatar.
- **Tienda:** inicio, catálogo con búsqueda, filtros y paginación, detalle de producto, carrito con IVA (15 %) y confirmación del pedido.
- **Pedidos:** historial por estado y detalle con barra de progreso.
- **Administración:** panel de indicadores, categorías, productos con foto y reposición de stock, pedidos, usuarios y notificaciones por correo.

## Tecnologías

| Área | Herramientas |
|---|---|
| Lenguaje e interfaz | Kotlin 2.2, Jetpack Compose, Material 3 |
| Arquitectura | Clean Architecture (dominio, datos, presentación), MVVM con `StateFlow` |
| Inyección de dependencias | Hilt con KSP |
| Red | Retrofit, OkHttp, Gson |
| Sesión | DataStore Preferences |
| Navegación e imágenes | Navigation Compose, Coil |
| Pruebas | JUnit 4 |

Requiere Android 8.0 (API 26) o superior.

## Cómo ejecutar

1. Clonar el repositorio y abrir la carpeta `kotlin_projects/shopapp` en Android Studio.
2. Esperar la sincronización de Gradle. Se necesita el SDK de Android 37.
3. Elegir un emulador o un celular con depuración USB y pulsar **Run**.

Desde la terminal, dentro de `kotlin_projects/shopapp`:

```bash
./gradlew assembleDebug       # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug        # instala en el dispositivo conectado
./gradlew testDebugUnitTest   # ejecuta los tests unitarios
```

La app usa por defecto la ShopAPI desplegada para el curso. Para usar un backend local, agregar en `local.properties`:

```properties
API_BASE_URL=http://10.0.2.2:8000/api/
```

Desde la app se puede crear una cuenta de cliente. El panel de administración requiere una cuenta staff, que no se publica en este repositorio.

## Estructura

```text
app/src/main/java/com/fernandez/shopapp/
├── domain/         modelos, contratos de repositorio y casos de uso
├── data/           Retrofit, DTO, sesión local y repositorios
├── di/             módulos de Hilt
├── presentation/   navegación, componentes, ViewModels y pantallas
└── theme/          colores, tipografía y formas
```

## Checkpoints

Cada checkpoint tiene su rama, conservada en el repositorio, y su pull request hacia `main`. El checkpoint 01 se desarrolló en [`kotlin_projects/movilshop`](../movilshop); desde el 02 el proyecto continúa en esta carpeta.

| N.º | Contenido | Rama | PR |
|---|---|---|---|
| 01 | Base del proyecto con Clean Architecture | `FEATURE-2026-15-12-SHOPAPP-CLEAN-ARCHITECTURE` | [#9](https://github.com/starx04/Programacion_IV_Fernandez/pull/9) |
| 02 | Red, DTO e interceptores JWT | `FEATURE-2026-17-12-SHOPAPP-CHECKPOINT-02-AUTH-INTERCEPTORES` | [#10](https://github.com/starx04/Programacion_IV_Fernandez/pull/10) |
| 03 | Inicio de sesión y registro | `FEATURE-2026-18-12-SHOPAPP-CHECKPOINT-03-LOGIN-REGISTRO` | [#11](https://github.com/starx04/Programacion_IV_Fernandez/pull/11) |
| 04 | Navegación, inicio y catálogo | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-04-NAVEGACION` | [#12](https://github.com/starx04/Programacion_IV_Fernandez/pull/12) |
| 05 | Detalle, carrito y confirmación de compra | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-05-CARRITO` | [#13](https://github.com/starx04/Programacion_IV_Fernandez/pull/13) |
| 06 | Pedidos y perfil | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-06-ORDENES` | [#14](https://github.com/starx04/Programacion_IV_Fernandez/pull/14) |
| 07 | Panel de administración e indicadores | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-07-DASHBOARD` | [#15](https://github.com/starx04/Programacion_IV_Fernandez/pull/15) |
| 08 | Administración de categorías | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-08-CATEGORIAS` | [#16](https://github.com/starx04/Programacion_IV_Fernandez/pull/16) |
| 09 | Administración de productos | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-09-PRODUCTOS` | [#17](https://github.com/starx04/Programacion_IV_Fernandez/pull/17) |
| 10 | Administración de pedidos | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-10-PEDIDOS-ADMIN` | [#18](https://github.com/starx04/Programacion_IV_Fernandez/pull/18) |
| 11 | Administración de usuarios | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-11-USUARIOS` | [#19](https://github.com/starx04/Programacion_IV_Fernandez/pull/19) |
| 12 | Foto de producto y avatar | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-12-IMAGENES` | [#20](https://github.com/starx04/Programacion_IV_Fernandez/pull/20) |
| 13 | Recuperar contraseña y notificaciones | `FEATURE-2026-30-12-SHOPAPP-CHECKPOINT-13-CORREOS` | [#21](https://github.com/starx04/Programacion_IV_Fernandez/pull/21) |

Después de los checkpoints, otras ramas completan la entrega: `SHOPAPP-TEMA-CLARO` (interfaz clara con contraste comprobado), `SHOPAPP-IDENTIFICACION` (nombre del autor en la app y este documento) y `SHOPAPP-AJUSTES` con `SHOPAPP-AJUSTES-LISTAS` (correcciones tras probar en un celular).
