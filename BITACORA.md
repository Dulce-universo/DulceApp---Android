# Bitácora de Dulcebot Android

## 2026-12-04 — Línea base y acceso al dispositivo

- ADB inicia correctamente fuera del sandbox y detecta un teléfono autorizado.
- Primera compilación (`gradlew.bat assembleDebug`): Kotlin compiló; el empaquetado falló porque faltaba `debug.keystore`.
- Se restauró el keystore local desde `debug.keystore.base64` (archivo ignorado por Git; no se modificaron fuentes).
- Segunda compilación: `BUILD SUCCESSFUL`.
- Instalación con `adb install -r`: bloqueada por el teléfono con `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`. Falta permitir la instalación por USB/aceptar el aviso en el dispositivo.
- Hallazgos prioritarios para próximas sesiones: el interceptor HTTP registra cuerpos completos; la API key se guarda en Room; migración Room destructiva al pasar a versión 3; los flujos de Google Sign-In, agente y multimedia son simulados; el XP se actualiza desde dos rutas con reglas distintas.

### Próximo paso

Permitir instalación por USB, instalar y abrir la APK, revisar pantalla inicial y errores de Logcat. Luego abordar el primer arreglo de seguridad y cubrirlo con una prueba verificable.

## 2026-12-04 — Seguridad de red: eliminar logs HTTP sensibles

- Cambio: se eliminó `HttpLoggingInterceptor` en nivel `BODY` de `LLMManager`; ya no se registran URL/query, cuerpo de solicitud ni respuesta del chat mediante ese interceptor.
- Verificación estática: búsqueda de `HttpLoggingInterceptor`, `loggingInterceptor` y `addInterceptor` en `LLMManager.kt` sin coincidencias.
- Prueba: `gradlew.bat assembleDebug` terminó con `BUILD SUCCESSFUL`; se generó una APK debug nueva.
- Límite: el teléfono Xiaomi sigue rechazando la instalación por USB (`INSTALL_FAILED_USER_RESTRICTED`), así que esta mejora no se ha instalado en el dispositivo. La prueba de arranque/UI sigue pendiente.

## 2026-12-04 — Build reproducible y segundo intento de instalación

- Cambio: se eliminó la firma debug que dependía de `${rootDir}/debug.keystore`; Gradle usa la firma estándar debug. README ya no pide editar `build.gradle.kts` manualmente.
- Verificación: `gradlew.bat assembleDebug` terminó con `BUILD SUCCESSFUL` luego del cambio.
- ADB: se detectó el Xiaomi `25100RA69G`; Logcat muestra la actividad de autorización de instalación de MIUI, pero la sesión termina como `INSTALL_FAILED_USER_RESTRICTED`. Tras habilitar instalación USB, los nuevos intentos todavía aparecen cancelados.
- Siguiente paso: aceptar el aviso de instalación en Seguridad de Xiaomi y continuar con arranque, Logcat y recorrido de pantallas.

## 2026-12-04 — Diagnóstico del rechazo guardado por MIUI

- El usuario confirmó que eligió “recordar mi elección” y luego “negar” en el aviso de instalación.
- ADB está autorizado y los flags del sistema muestran depuración activa; MIUI ya no presenta la ventana y sigue cancelando instalaciones.
- Próximo paso acordado: revisar en Ajustes → Apps → Permisos → Instalar vía USB la entrada/permiso que quedó denegado, permitirla y volver a instalar por USB.

## 2026-12-05 — Simulación de onboarding y flujo de instalación

- Se sustituyó la captura de texto de plantilla por `OnboardingScreenshotTest.kt`, que renderiza `MainAppContainer`, comprueba que “Continuar con Google” aparece y captura `onboarding.png` con Robolectric/RoboRazzi.
- Prueba: `gradlew.bat recordRoborazziDebug` terminó en `BUILD SUCCESSFUL`; la aserción de UI pasó y la captura real quedó en `app/src/test/screenshots/onboarding.png`.
- ADB: el teléfono está conectado por USB. MIUI sigue rechazando `adb install` porque se recordó “Negar”. La APK se copió a Descargas y se abrió explícitamente con el instalador de Android; la pantalla activa ahora es Google Play Protect. Falta que el usuario revise/acepte el aviso del sistema y confirme si instala.
- No se borraron datos de Seguridad de MIUI ni se desactivó Play Protect.

## 2026-12-05 — Prueba real en teléfono y corrección visual del agente

- Instalación: MIUI seguía rechazando `adb install` por la decisión guardada “recordar/negAR”. La APK se copió por USB a Descargas y se abrió explícitamente con `com.google.android.packageinstaller`; Play Protect indicó que no encontró amenazas y el paquete `com.aistudio.dulceapp.jkvxpt` quedó instalado. No se borraron datos de Seguridad ni se desactivó Play Protect.
- Arranque real: `MainActivity` abrió en el teléfono y no hubo `FATAL EXCEPTION` de AndroidRuntime. Se observó que los datos locales restauran una sesión de Sebas y abren directo el chat.
- Navegación real: se abrieron Multimedia y Agente. El flujo no modificó recuerdos ni envió mensajes.
- Hallazgo visual del agente: en el teléfono, los botones recortaban las etiquetas (“Whats”, “Histori”, “Crear”, “Plan”).
- Cambio pendiente de instalar en el teléfono: botones del agente ahora tienen padding reducido, altura de 72 dp y etiquetas centradas de hasta dos líneas.
- Simulación visual: `OnboardingScreenshotTest.kt` ahora comprueba onboarding y las cuatro etiquetas del agente; `recordRoborazziDebug` terminó en `BUILD SUCCESSFUL`. XML: 2 pruebas, 0 fallas. Capturas: `app/src/test/screenshots/onboarding.png` y `app/src/test/screenshots/agent.png`; la captura de agente muestra completos WhatsApp, Historial Notis, Crear Alarma y Plan Cartagena.

### Próxima sesión

1. Recompilar con `assembleDebug`.
2. Actualizar la app del teléfono copiando la APK a Descargas y abriéndola con el instalador del sistema (el rechazo ADB recordado puede persistir).
3. Revisar en el teléfono las etiquetas del agente ya corregidas y recorrer la acción simulada sin enviar mensajes reales.
4. Continuar con el siguiente riesgo del plan: migración Room destructiva y doble cálculo de XP.

## 2026-12-05 — Persistencia, clave segura y estilo Liquid Glass

- Base de datos: Room subió a v4 con migraciones explícitas v2→v3→v4. Se conserva el contenido existente de mensajes, recuerdos y ajustes; se eliminó el fallback destructivo. La migración v3→v4 pasa la Gemini API key a almacenamiento cifrado y elimina su columna de Room.
- Seguridad: nueva `GeminiApiKeyStore` cifra con AES-GCM y Android Keystore; la clave no se vuelve a mostrar en UI ni se incluye en logs. Se excluyó la preferencia cifrada de copias de seguridad/restauraciones entre dispositivos. La prueba de migración Robolectric abrió una base v2 con datos sembrados y verificó que mensajes, recuerdo, nivel/XP y ajustes permanecen.
- Progresión: repositorio queda como fuente única de XP. Se quitó del ViewModel el segundo cálculo (+3 y umbrales incompatibles); el envío de mensajes ya no suma XP dos veces.
- Diseño: se creó `LiquidGlass.kt` con fondo ambiental, superficies translúcidas, bordes luminosos y elevación suave. Se aplicó a chat, composer, navegación, afinidad, configuración, memorias, agente y multimedia. Las capturas simuladas están en `app/src/test/screenshots/liquid-glass-chat.png` y `app/src/test/screenshots/liquid-glass-memory.png`.
- Verificación local final: `gradlew.bat assembleDebug testDebugUnitTest recordRoborazziDebug` terminó `BUILD SUCCESSFUL`; pruebas de migración, onboarding, agente, chat y memoria completadas.
- Dispositivo: `adb install -r app/build/outputs/apk/debug/app-debug.apk` terminó `Success`; se abrió DulceApp en el Xiaomi `25100RA69G`, chat visible en captura `app/build/device-liquid-glass-final.png`, sin errores fatales de AndroidRuntime. No se cambió la sesión ni se activó ninguna acción simulada del agente.
- README: se reemplazó la plantilla de AI Studio por instrucciones de Android, matriz honesta de funciones disponibles/pendientes, comandos de compilación y guía de firma release.
- GitHub: el conector ya está disponible y confirmó el repo `Dulce-universo/DulceApp---Android`, público, con permisos push/admin. El `origin` local apunta al nombre anterior `SebasGonzalez/DulceApp---Android` y GitHub lo resuelve al repositorio actual. No se subieron cambios todavía. El inventario de archivos del workspace no encontró credenciales reales; la única coincidencia del patrón fue el valor de ejemplo de `.env.example`.
- Release: no se encontraron `my-upload-key.jks`, `KEYSTORE_PATH`, `STORE_PASSWORD` ni `KEY_PASSWORD`. La tarea `assembleRelease` empezó y se detuvo al pedir el usuario pausar; por eso no hay una APK release verificada ni publicada. El APK instalado es debug. El conector de GitHub expuesto aquí no tiene operación de crear release/cargar assets; esta ruta debe resolverse al retomar.
- Pausa solicitada por el usuario a las 14:39, hora de Colombia. Estado al retomar: cambios locales sin commit/push; debug instalado y validado; confirmar un método seguro de firma release antes de crear/publicar el APK.

### Retomar esta noche

1. Revisar el diff y el keystore debug versionado antes de publicar en el repo público.
2. Confirmar la estrategia segura de firma release; no reutilizar ni subir una clave privada al repositorio.
3. Completar `assembleRelease`, firmar/verificar el APK y preparar la publicación GitHub con README y asset.
4. Actualizar esta bitácora con commit, rama/release y enlace final; seguir el plan por etapas.

## 2026-12-05 — APK corregida verificada en el teléfono

- `gradlew.bat assembleDebug`: `BUILD SUCCESSFUL` después de corregir el layout de los cuatro botones del agente.
- El usuario actualizó la app desde el instalador de Android; `lastUpdateTime=2026-12-05 13:58:26`, `versionCode=1`, `versionName=1.0`.
- Se abrió `MainActivity` y la pestaña Agente. Captura física `app/build/device-agent-updated.png`: WhatsApp, Historial Notis, Crear Alarma y Plan Cartagena se muestran completos.
- `adb logcat -d -t 1500 -s AndroidRuntime:E` no mostró errores fatales.
- El rechazo recordado de `adb install` sigue sin restablecerse; la actualización por instalador normal funcionó.
- Las acciones del Agente siguen siendo simuladas; no se ejecutó ningún mensaje, alarma ni acción real durante esta revisión.

### Siguiente incremento recomendado

Empezar por seguridad y persistencia antes de ampliar capacidades: migración Room sin borrado y eliminación del API key en texto plano. Después, escoger e implementar el primer flujo de voz de extremo a extremo.

- Nota de entorno al retomar: `git status` y `git rev-parse --show-toplevel` devolvieron `fatal: this operation must be run in a work tree`, aunque `.git` existe. Revisar configuración/ruta de Git antes de intentar commits.

## 2026-12-05 — Incremento seguro de beta y publicación incremental

- Validación local: `assembleDebug testDebugUnitTest recordRoborazziDebug` había terminado correctamente antes de esta sesión. En esta sesión se verificó la APK release con `apksigner`; el paquete sigue siendo `com.aistudio.dulceapp.jkvxpt`, `versionCode=1` y `versionName=1.0`. No se usó ADB ni se volvió a conectar el teléfono.
- Firma: la APK beta está firmada con el certificado local de desarrollo que permite actualizar la instalación de prueba actual. El keystore y sus contraseñas están fuera del repositorio. Esta no es una firma de producción; README y notas de release lo dejan explícito.
- Artefactos: `releases/DulceApp-1.0.0-beta.1.apk` (12,891,967 bytes), checksum SHA-256 `2e18112f8bb3cdca472cc3108db555b8a129323b8ddde296bc39900e86141370`, y notas `releases/RELEASE_NOTES.md`.
- Publicación automática: `.github/workflows/publish-release.yml` crea un prerelease y adjunta APK/checksum al subir un tag `v*`. La rama se propondrá mediante PR borrador; el `main` no se modifica directamente.
- Protección de secretos: `.gitignore` excluye keystores, APK genéricas y logs de crash. Se quitó del árbol actual el antiguo `debug.keystore.base64`; el historial Git existente no se reescribió. El certificado de la APK no revela la clave privada.
- Seguridad funcional ya cubierta en el incremento: Room v4 conserva datos vía migraciones explícitas; la Gemini API key usa Android Keystore/AES-GCM y queda fuera de backup; se retiró el doble incremento de XP. Las capacidades de web, login Google real, voz integral, domótica y acciones del sistema siguen declaradas como pendientes/simuladas.
- Estado de hardware: servidor ADB detenido por petición del usuario. No se ejecutaron comandos ADB en esta sesión. Desconectar físicamente el cable USB sigue requiriendo hacerlo en el teléfono/PC.
- Siguiente: revisar resultados de GitHub Actions tras el tag beta, confirmar que el usuario recibió la APK desde Releases y abrir una tarea separada para primera capacidad real (voz segura o búsqueda web) antes de activar controles del teléfono/domótica.

## 2026-12-05 — Release beta publicado

- GitHub Actions `Publicar beta de DulceApp` terminó correctamente (run #1) para el tag `v1.0.0-beta.1` y generó el prerelease con APK y checksum.
- Rama subida: `codex/liquid-glass-secure-beta`, commit inicial `0fac912567b0f47e0b0dcafe57d17ad0216f1abe`; el tag apunta a ese commit. El `main` permanece sin cambios.
- El conector GitHub devolvió HTTP 403 al crear el PR (“Resource not accessible by integration”). No se forzó el merge. Comparación lista para abrir el PR: https://github.com/Dulce-universo/DulceApp---Android/compare/main...codex/liquid-glass-secure-beta?expand=1
- Enlace release: https://github.com/Dulce-universo/DulceApp---Android/releases/tag/v1.0.0-beta.1

## 2026-12-05 — Primera entrada de voz conectada

- Se retiró la interacción simulada del círculo de voz que enviaba frases aleatorias. Ahora inicia `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` con idioma `es-CO`, modelo libre, una sola transcripción y prompt claro.
- La transcripción reconocida se envía a `AssistantViewModel.sendMessage`; la respuesta usa la síntesis Android existente cuando la voz está habilitada. El control/captura queda bajo el servicio de reconocimiento del sistema. Se muestran mensajes si no hay servicio o se deniega la autorización.
- Se agregó etiqueta visible “Toca y habla” en el círculo y texto de guía actualizado luego de inspeccionar la captura simulada. Captura: `app/src/test/screenshots/voice-input.png`.
- Pruebas: `testDebugUnitTest recordRoborazziDebug assembleRelease` terminó `BUILD SUCCESSFUL`. Suite: 9 pruebas; 0 fallas. Nueva `SpeechInputTest` valida acción, idioma colombiano, máximo de resultados y prompt; `LiquidGlassScreensTest` valida el flujo visual del modo de voz. Captura visual revisada.
- Beta: versión incrementada a `1.1.0-beta.2`, `versionCode=2`. Release APK pasó `apksigner verify` y mantiene el certificado local de desarrollo compatible con la instalación beta anterior. Tamaño 12,891,979 bytes; SHA-256 `d9571a6cf052d3ad836fe031710378c6f31f0613d59815811402a9e1a0f9ee66`.
- Hardware: el teléfono sigue desconectado/ADB apagado como pidió el usuario; no se pudo probar reconocimiento en el Xiaomi. El proveedor de reconocimiento y su disponibilidad dependen del teléfono y deben verificarse cuando el usuario regrese.
- Límite: es voz de una intervención; no hay escucha continua ni palabra de activación. No se ha habilitado control real del celular ni domótica.
- Publicación: el workflow ahora toma el nombre de APK según el tag, listo para `v1.1.0-beta.2`.
- Confirmación remota: GitHub Actions run #2 finalizó con éxito y el Release `v1.1.0-beta.2` contiene `DulceApp-1.1.0-beta.2.apk` (12,891,979 bytes) y su checksum. El `.sha256` descargado de Releases coincide exactamente con el generado localmente.
