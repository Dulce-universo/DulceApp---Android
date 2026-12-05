# DulceApp 1.0.0-beta.1

Beta de desarrollo de DulceApp para pruebas personales en Android.

- APK compilada localmente y firmada con la clave privada local que actualiza la instalación de prueba existente.
- SHA-256 incluido como asset separado.
- No es una firma de publicación para distribución general.
- No conecta Google Sign-In, búsquedas web, domótica ni acciones reales del agente; consultar README y BITACORA para el estado funcional.
- No se incluyen keystore, contraseñas ni credenciales.

Verificación en PowerShell:

```powershell
Get-FileHash .\DulceApp-1.0.0-beta.1.apk -Algorithm SHA256
```
