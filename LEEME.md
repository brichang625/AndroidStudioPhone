# ConexionBD

Proyecto Java con vistas XML y SQLite. Abre esta carpeta desde Android Studio con **Open**.

## Uso

- Escribe Nombre y Apellido y pulsa Guardar. El ID se genera automáticamente; Guardar siempre crea una persona nueva.
- Escribe un ID y pulsa Consultar para recuperar una persona.
- Con el ID y los datos completados, pulsa Modificar.
- Para borrar, escribe el ID y pulsa Eliminar; confirma en el diálogo.
- Listado muestra todas las personas. Regresar vuelve al formulario.
- Limpiar vacía el formulario sin borrar registros.

Los datos se conservan al cerrar la app. No requiere instalar SQLite en el Mac ni permisos de internet.

## Reconstrucción de la clase

Se conservaron FeedReaderContract, FeedReaderDbHelper y los métodos fotografiados de DynamicTable.
MainActivity, Listado, el formulario y el método adicional crearTabla() son una implementación nueva.
activity_listado.xml reproduce la estructura visible, con tamaños aproximados.
Se usa Activity del SDK para evitar dependencias AndroidX; el MainActivity inicial de PrimerApp no se reutiliza.
La política de actualización de base de datos de las fotos borra la tabla si cambia DATABASE_VERSION.

## Compilación

Se utiliza AGP 8.13.2 con Gradle 8.13 y JDK 17 o compatible. Android Studio debe descargar el SDK 36 y las dependencias si faltan.

Si Gradle indica «Unsupported class file major version 69», selecciona JDK 17 en Android Studio → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK. El Java 25 integrado en esta instalación de Android Studio no es compatible con Gradle 8.13.

Referencia de compatibilidad: https://developer.android.com/build/releases/agp-8-13-0-release-notes

En este Mac también se descargó un JDK 17 temporal en:
`/Users/brnchng/Documents/Codex/2026-11-05/c/work/jdk17/Contents/Home`
Puedes seleccionarlo como Gradle JDK.

## Verificación realizada

`assembleDebug`: compilación completa correcta. Recursos XML y Java compilados. Se comprobó el ciclo SQL de insertar, consultar, modificar y eliminar. Pendiente probar la interacción visual en emulador o teléfono.

Actualización: crearCabecera(), crearFilas() y parametrosCelda() coinciden con las fotos recibidas. Se conserva crearTabla() como método adicional para integrarlos con Listado. Compilación actualizada correcta.

Listado: campos cabecera/datos y estructura visible de onCreate ajustados a las fotos del 10 de noviembre. La continuación del else ya está confirmada por la foto. TraerDatos() y el cierre de recursos siguen siendo propios. Se conserva Activity del SDK en lugar de AppCompatActivity para mantener la configuración actual sin AndroidX.

TraerDatos(): incorporados db, projection y sortOrder de la foto; el listado se ordena por apellido ascendente. El final de la consulta, lectura del cursor y manejo de errores siguen siendo propios. onDestroy coincide con la foto.

TraerDatos() completado según las fotos: consulta por apellido ASC, String[3], getColumnIndexOrThrow y datos.add(fila). Eliminados el catch y datos.clear() propios para reproducir el método. Listado todavía conserva Activity en lugar de AppCompatActivity y el listener propio de Regresar.

MainActivity: incorporadas declaraciones individuales, inicialización del helper tras findViewById, Listar(View vista) y comienzo de Guardar(View vista), incluido el mensaje «Ingrese nombre y apellido». Final de Guardar, mostrarMensaje, conexiones de botones y otras operaciones conservan implementación propia. Activity sigue en lugar de AppCompatActivity.

Guardar(View vista) completo según las fotos: db.insert, newRowId == -1 y mensaje «Se guardó el registro con clave: ». Las demás operaciones y mostrarMensaje siguen siendo propios.

Revisión de las siete fotos: Buscar y Eliminar incorporados con nombres y mensajes originales. Guardar, Listar y campos confirmados. leerId y limpiarCampos conservan cuerpos provisionales propios; UPDATE no aparece. Se conserva Activity en lugar de AppCompatActivity. Eliminar ahora borra directamente como en clase, sin diálogo previo. Compilación correcta.

leerId, limpiarCampos y mostrarMensaje ya reproducen las últimas fotos. leerId solo comprueba campo vacío y mostrarMensaje usa LENGTH_LONG. Modificar conserva la validación propia obtenerId. Compilación correcta.
