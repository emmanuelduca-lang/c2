TangoTutor - Proyecto Android Studio (Kotlin + Jetpack Compose + Room)

Qué incluye:
- Pantallas: Playlists (guardar URLs de YouTube Music), Clases (registrar resumen por fecha),
  Alumnos (registro y seguimiento), Pagos (marcar pagos).
- Base de datos local Room.
- Proyecto listo para abrir en Android Studio. Reemplaza el logo en app/src/main/res/mipmap-*/ic_launcher.png

Cómo abrir y generar APK (tu Android Studio ya instalado):
1) Descomprime tango_tutor_app.zip y abre la carpeta en Android Studio.
2) Deja que Gradle sincronice (necesita conexión para descargar dependencias).
3) Conecta un dispositivo o usa un AVD, luego Build > Build Bundle(s) / APK(s) > Build APK(s).
4) Si aparece error por versiones, actualiza plugin Kotlin/AGP o ajusta versiones en build.gradle.kts.

Notas/Decisiones tomadas:
- No uso la API oficial de YouTube Music (no pública): la app permite guardar URLs de música/playlist/copiar enlaces desde YouTube Music y abrirlos con Intent.
- El registro de clases es manual (resumen textual por fecha).
- Seguimiento de alumnos: campos 'progress' y 'notes'.
- Pagos: se agrega por nombre de alumno (busca por nombre existente). Puedes mejorar la UI y agregar filtros.
- Logo/imagenes: sustituir los iconos en res/mipmap-*.

Siguientes mejoras (si querés que haga más):
- Autocompletar alumno al registrar pagos, exportar a CSV, respaldos en Google Drive, sincronización cloud.
- Mejor manejo de threads (actualmente uso allowMainThreadQueries para simplicidad).
