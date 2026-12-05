# DulceApp para Android

DulceApp es una asistente Android en desarrollo, con una interfaz Liquid Glass, conversación con memoria local y una conexión opcional a Gemini. El proyecto se está completando por etapas; esta página distingue las funciones operativas de las que todavía están en construcción.

## Estado actual

| Área | Estado |
| --- | --- |
| Acceso | La pantalla y el perfil local están disponibles; el inicio de sesión real con Google aún no está conectado. |
| Conversación y memoria | Chat e historial locales con recuerdos persistidos en Room. |
| IA en la nube | Gemini opcional mediante una API key del usuario; la clave se cifra con Android Keystore. |
| Voz | Entrada por reconocimiento de voz de Android (es-CO), transcripción enviada al chat y respuesta por síntesis Android cuando está habilitada. La conversación continua manos libres sigue pendiente. |
| Acciones del teléfono | La pantalla de agente aún es una simulación; no ejecuta acciones reales del sistema. |
| Búsquedas web | Pendiente. |
| Domótica | Pendiente. |
| Persistencia | Migraciones Room v2 → v3 → v4 conservan mensajes, recuerdos y ajustes. |

## Abrir el proyecto

1. Instala Android Studio y el SDK de Android 36.
2. Abre la carpeta del proyecto en Android Studio y espera a que Gradle termine la sincronización.
3. Conecta un dispositivo Android con depuración USB o inicia un emulador.
4. Ejecuta la configuración `app` o usa `./gradlew.bat installDebug` en PowerShell.
5. Para usar Gemini, abre Aura/Memo → Motor de Inteligencia → API Key de Gemini. La clave se guarda cifrada en el dispositivo y no se versiona en Git.

La compilación necesita JDK 17. El archivo `.env` es opcional para esta app; no pongas credenciales en el código ni en archivos versionados.

## Compilar y verificar

```powershell
./gradlew.bat assembleDebug
./gradlew.bat testDebugUnitTest
./gradlew.bat recordRoborazziDebug
```

La APK de depuración queda en `app/build/outputs/apk/debug/app-debug.apk`.

## APK beta para pruebas

La beta más reciente está disponible en [GitHub Releases](https://github.com/Dulce-universo/DulceApp---Android/releases). La `1.1.0-beta.2` añade entrada de voz en español de Colombia. Descarga `DulceApp-1.1.0-beta.2.apk` y verifica el archivo con el SHA-256 incluido junto al APK. Esta es una compilación beta de desarrollo, firmada localmente para permitir actualizar la instalación de prueba existente; no es una firma de publicación para distribución general.

La clave privada y sus contraseñas quedan fuera del repositorio. Para compilar otra APK local, configura `DULCE_RELEASE_KEYSTORE`, `DULCE_RELEASE_STORE_PASSWORD`, `DULCE_RELEASE_KEY_PASSWORD` y `DULCE_RELEASE_KEY_ALIAS` en `gradle.properties` del usuario o como variables de entorno y ejecuta:

```powershell
./gradlew.bat assembleRelease
```

El flujo de GitHub Actions publica el APK y checksum correspondiente al tag `v*`. Una futura publicación estable requiere una clave de firma de producción protegida y una revisión de permisos/capacidades.
## Registro y plan

Consulta [BITACORA.md](BITACORA.md) para el historial de cambios, pruebas en el dispositivo y las siguientes etapas de voz, búsquedas, acciones Android y domótica.
