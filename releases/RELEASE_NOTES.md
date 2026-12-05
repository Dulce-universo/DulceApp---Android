# DulceApp 1.1.0-beta.2

Beta de desarrollo para pruebas personales en Android.

- La entrada de voz usa el reconocimiento de Android en español de Colombia (`es-CO`), muestra el flujo de voz del sistema y envía la transcripción al chat. La respuesta hablada depende de que la síntesis de voz esté habilitada en DulceApp.
- El modo de voz es de una intervención por vez; escucha continua y activación por palabra clave no están implementadas.
- Incluye el diseño Liquid Glass y las correcciones de persistencia/almacenamiento seguro de la beta anterior.
- No conecta Google Sign-In, búsqueda web, domótica ni acciones reales del sistema; revisar README y BITACORA para el estado completo.
- APK de desarrollo firmada localmente para permitir actualización de la instalación de prueba existente. No es firma de producción.
- SHA-256 adjunto como asset. No se incluyen keystore, contraseñas ni credenciales.

Verificación en PowerShell:

```powershell
Get-FileHash .\DulceApp-1.1.0-beta.2.apk -Algorithm SHA256
```
